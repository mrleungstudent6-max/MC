package vectorwing.farmersdelight.common;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import vectorwing.farmersdelight.FarmersDelight;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Minimal file-backed loader for {@link Configuration} (replaces NeoForge ModConfigSpec), using Gson only.
 * <ul>
 *     <li>{@code config/farmersdelight-common.json}: COMMON values, grouped by category objects.</li>
 *     <li>{@code config/farmersdelight-client.json}: CLIENT values (loaded only in a client environment).</li>
 * </ul>
 * Missing or malformed files/keys keep their defaults; the full tree (with {@code _<key>} comment siblings) is written
 * back so new keys appear after upgrades. No live reload and no syncing (values are read on the logical side that uses them).
 */
public final class ConfigLoader
{
	public static final String COMMON_FILE = FarmersDelight.MODID + "-common.json";
	public static final String CLIENT_FILE = FarmersDelight.MODID + "-client.json";
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
	private static boolean loaded = false;

	private ConfigLoader() {
	}

	/** Loads COMMON values, plus CLIENT values when running on a physical client. Idempotent. */
	public static synchronized void load() {
		if (loaded) return;
		loaded = true;
		Path dir = FabricLoader.getInstance().getConfigDir();
		load(dir.resolve(COMMON_FILE), Configuration.Side.COMMON);
		if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
			load(dir.resolve(CLIENT_FILE), Configuration.Side.CLIENT);
		}
	}

	public static void load(Path file, Configuration.Side side) {
		List<Configuration.Value<?>> values = new ArrayList<>();
		for (Configuration.Value<?> value : Configuration.ALL) {
			if (value.side == side) values.add(value);
		}

		JsonObject root = new JsonObject();
		if (Files.exists(file)) {
			try {
				JsonElement parsed = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8));
				if (parsed.isJsonObject()) {
					root = parsed.getAsJsonObject();
				} else {
					FarmersDelight.LOGGER.warn("Config file {} is not a JSON object; using defaults", file);
				}
			} catch (IOException | RuntimeException e) {
				FarmersDelight.LOGGER.warn("Could not read config file {}; using defaults", file, e);
				root = new JsonObject();
			}
		}

		for (Configuration.Value<?> value : values) {
			JsonObject category = categoryObject(root, value.category);
			JsonElement element = category.get(value.key);
			if (element != null) {
				try {
					decode(value, element);
				} catch (RuntimeException e) {
					FarmersDelight.LOGGER.warn("Invalid value for config '{}' in {}; using default", value.key, file);
				}
			}
			category.add(value.key, encode(value.get()));
			category.addProperty("_" + value.key, value.comment);
		}

		try {
			Files.createDirectories(file.getParent());
			Files.writeString(file, GSON.toJson(root), StandardCharsets.UTF_8);
		} catch (IOException e) {
			FarmersDelight.LOGGER.warn("Could not write config file {}", file, e);
		}
	}

	private static JsonObject categoryObject(JsonObject root, String category) {
		JsonObject current = root;
		if (category.isEmpty()) return current;
		for (String part : category.split("\\.")) {
			JsonElement child = current.get(part);
			if (child == null || !child.isJsonObject()) {
				child = new JsonObject();
				current.add(part, child);
			}
			current = child.getAsJsonObject();
		}
		return current;
	}

	@SuppressWarnings("unchecked")
	private static <T> void decode(Configuration.Value<T> value, JsonElement element) {
		Object def = value.defaultValue;
		Object result;
		if (def instanceof Boolean) {
			result = element.getAsJsonPrimitive().getAsBoolean();
		} else if (def instanceof Double) {
			double d = element.getAsJsonPrimitive().getAsDouble();
			if (value.min != null) d = Math.max(value.min, d);
			if (value.max != null) d = Math.min(value.max, d);
			result = d;
		} else if (def instanceof Integer) {
			result = element.getAsJsonPrimitive().getAsInt();
		} else if (def instanceof String) {
			result = element.getAsJsonPrimitive().getAsString();
		} else if (def instanceof List<?>) {
			List<String> list = new ArrayList<>();
			for (JsonElement e : element.getAsJsonArray()) {
				list.add(e.getAsString());
			}
			result = List.copyOf(list);
		} else {
			throw new IllegalStateException("Unsupported config type for " + value.key);
		}
		value.set((T) result);
	}

	private static JsonElement encode(Object value) {
		if (value instanceof Boolean b) return new JsonPrimitive(b);
		if (value instanceof Number n) return new JsonPrimitive(n);
		if (value instanceof String s) return new JsonPrimitive(s);
		if (value instanceof List<?> list) {
			JsonArray array = new JsonArray();
			list.forEach(e -> array.add(String.valueOf(e)));
			return array;
		}
		throw new IllegalStateException("Unsupported config value " + value);
	}
}
