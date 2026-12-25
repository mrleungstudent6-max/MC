package thetadev.constructionwand.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import thetadev.constructionwand.ConstructionWand;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Small JSON config, identical on all loaders. The same entry list drives the file,
 * the server to client sync and the config screen.
 */
public final class Config
{
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    public final String fileName;
    private final Map<String, Entry<?>> entries = new LinkedHashMap<>();
    private Path file;
    /** True while values received from a remote server are in effect. */
    private boolean remote;

    public Config(String fileName) {
        this.fileName = fileName;
    }

    public List<Entry<?>> entries() {
        return new ArrayList<>(entries.values());
    }

    public Entry<?> entry(String path) {
        return entries.get(path);
    }

    public boolean isRemote() {
        return remote;
    }

    public BoolEntry bool(String path, boolean def, String comment) {
        return add(new BoolEntry(path, def, comment));
    }

    public IntEntry integer(String path, int def, int min, int max, String comment) {
        return add(new IntEntry(path, def, min, max, comment));
    }

    public ListEntry list(String path, List<String> def, String comment) {
        return add(new ListEntry(path, def, comment));
    }

    public KeyEntry key(String path, String def, String comment) {
        return add(new KeyEntry(path, def, comment));
    }

    private <E extends Entry<?>> E add(E entry) {
        entries.put(entry.path, entry);
        return entry;
    }

    public synchronized void load(Path dir) {
        file = dir.resolve(fileName);
        if(Files.exists(file)) {
            try {
                JsonObject root = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
                for(Entry<?> e : entries.values()) {
                    JsonElement el = find(root, e.path);
                    if(el != null) e.readLocal(el);
                }
            } catch(IOException | RuntimeException ex) {
                // Keep the broken file so that the user can fix it, run with defaults
                ConstructionWand.LOGGER.error("Could not read config {}, using default values", file, ex);
                return;
            }
        }
        // Also adds options that are new in this version
        save();
    }

    public synchronized void save() {
        if(file == null) return;
        JsonObject root = new JsonObject();
        JsonObject help = new JsonObject();
        for(Entry<?> e : entries.values()) {
            put(root, e.path, e.writeLocal());
            help.addProperty(e.path, e.describe());
        }
        root.add("_comments", help);
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(root));
        } catch(IOException ex) {
            ConstructionWand.LOGGER.error("Could not write config {}", file, ex);
        }
    }

    /** Flat JSON of the local values, sent to clients on login. */
    public String toNetwork() {
        JsonObject o = new JsonObject();
        for(Entry<?> e : entries.values()) o.add(e.path, e.writeLocal());
        return o.toString();
    }

    public void applyRemote(String json) {
        clearRemote();
        try {
            JsonObject o = JsonParser.parseString(json).getAsJsonObject();
            for(Entry<?> e : entries.values()) {
                if(o.has(e.path)) e.readRemote(o.get(e.path));
            }
            remote = true;
        } catch(RuntimeException ex) {
            ConstructionWand.LOGGER.error("Received invalid server config", ex);
            clearRemote();
        }
    }

    public void clearRemote() {
        remote = false;
        for(Entry<?> e : entries.values()) e.remote = null;
    }

    private static JsonElement find(JsonObject root, String path) {
        JsonElement cur = root;
        for(String part : path.split("\\.")) {
            if(cur == null || !cur.isJsonObject()) return null;
            cur = cur.getAsJsonObject().get(part);
        }
        return cur;
    }

    private static void put(JsonObject root, String path, JsonElement value) {
        String[] parts = path.split("\\.");
        JsonObject cur = root;
        for(int i = 0; i < parts.length - 1; i++) {
            if(!cur.has(parts[i])) cur.add(parts[i], new JsonObject());
            cur = cur.getAsJsonObject(parts[i]);
        }
        cur.add(parts[parts.length - 1], value);
    }

    public abstract static class Entry<T>
    {
        public final String path;
        public final T def;
        public final String comment;
        private volatile T local;
        private volatile T remote;

        Entry(String path, T def, String comment) {
            this.path = path;
            this.def = def;
            this.local = def;
            this.comment = comment;
        }

        /** Value in effect: the server's value while connected to a remote server, otherwise the local one. */
        public T get() {
            T r = remote;
            return r != null ? r : local;
        }

        public void set(T value) {
            local = sanitize(value);
        }

        public String translationKey() {
            return ConstructionWand.MODID + ".config." + path;
        }

        T sanitize(T value) {
            return value;
        }

        /** Returns null if the element has the wrong type. */
        abstract T parse(JsonElement el);

        abstract JsonElement write(T value);

        String describe() {
            return comment;
        }

        private T parseSafe(JsonElement el) {
            try {
                T val = parse(el);
                if(val != null) return sanitize(val);
            } catch(RuntimeException ignored) {
                // Reported below
            }
            ConstructionWand.LOGGER.warn("Invalid value for config option {}: {}", path, el);
            return def;
        }

        void readLocal(JsonElement el) {
            local = parseSafe(el);
        }

        void readRemote(JsonElement el) {
            remote = parseSafe(el);
        }

        JsonElement writeLocal() {
            return write(local);
        }
    }

    public static final class BoolEntry extends Entry<Boolean>
    {
        BoolEntry(String path, boolean def, String comment) {
            super(path, def, comment);
        }

        @Override
        Boolean parse(JsonElement el) {
            JsonPrimitive p = el.getAsJsonPrimitive();
            return p.isBoolean() ? p.getAsBoolean() : null;
        }

        @Override
        JsonElement write(Boolean value) {
            return new JsonPrimitive(value);
        }
    }

    public static final class IntEntry extends Entry<Integer>
    {
        public final int min;
        public final int max;

        IntEntry(String path, int def, int min, int max, String comment) {
            super(path, def, comment);
            this.min = min;
            this.max = max;
        }

        @Override
        Integer sanitize(Integer value) {
            return Math.max(min, Math.min(max, value));
        }

        @Override
        Integer parse(JsonElement el) {
            return el.getAsInt();
        }

        @Override
        JsonElement write(Integer value) {
            return new JsonPrimitive(value);
        }

        @Override
        String describe() {
            return comment + " [" + min + " - " + max + ", default " + def + "]";
        }
    }

    public static final class ListEntry extends Entry<List<String>>
    {
        ListEntry(String path, List<String> def, String comment) {
            super(path, List.copyOf(def), comment);
        }

        @Override
        List<String> sanitize(List<String> value) {
            return List.copyOf(value);
        }

        @Override
        List<String> parse(JsonElement el) {
            List<String> res = new ArrayList<>();
            for(JsonElement e : el.getAsJsonArray()) res.add(e.getAsString());
            return res;
        }

        @Override
        JsonElement write(List<String> value) {
            JsonArray arr = new JsonArray();
            value.forEach(arr::add);
            return arr;
        }
    }

    /** Stores a key by its Minecraft name (e.g. key.keyboard.left.control), as numeric key codes changed in 26.3. */
    public static final class KeyEntry extends Entry<String>
    {
        KeyEntry(String path, String def, String comment) {
            super(path, def, comment);
        }

        @Override
        String parse(JsonElement el) {
            return el.getAsString();
        }

        @Override
        JsonElement write(String value) {
            return new JsonPrimitive(value);
        }
    }
}
