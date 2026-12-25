package thetadev.constructionwand.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
//#if MC >= 12109
import net.minecraft.client.input.KeyEvent;
//#endif
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import thetadev.constructionwand.ConstructionWand;
import thetadev.constructionwand.config.Config;
import thetadev.constructionwand.config.ConfigClient;
import thetadev.constructionwand.config.ConfigServer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Config screen, built from the entries of both configs. Uses vanilla widgets only,
 * so it needs no config library and works the same on every loader.
 * Changes are kept in this screen until "Done" is pressed.
 */
public class ScreenConfig extends Screen
{
    private static final String KEY = ConstructionWand.MODID + ".config.";
    private static final int WIDTH = 310;
    private static final int COL_WIDTH = 150;
    private static final int ROW_HEIGHT = 24;
    private static final int TOP = 58;
    private static final int COLOR_OK = 0xFFE0E0E0;
    private static final int COLOR_ERROR = 0xFFFF5555;

    private record Category(String name, Config config, List<Config.Entry<?>> entries) {}

    /** One row holds either two half width entries or a single full width one */
    private record Page(Category category, int number, int total, List<List<Config.Entry<?>>> rows) {}

    private final Screen parent;
    private final List<Category> categories = new ArrayList<>();
    private final Map<Config.Entry<?>, Object> values = new HashMap<>();
    /** Raw text of edit boxes, kept so that invalid input survives resizing and page changes */
    private final Map<Config.Entry<?>, String> texts = new HashMap<>();
    private final Set<Config.Entry<?>> invalid = new HashSet<>();

    private int page;
    private Config.KeyEntry waitingForKey;
    private Button doneButton;

    public ScreenConfig(Screen parent) {
        super(Component.translatable(KEY + "title"));
        this.parent = parent;
        addCategories(ConfigClient.CONFIG, "client");
        addCategories(ConfigServer.CONFIG, null);
    }

    private void addCategories(Config config, String forcedName) {
        Map<String, Category> byName = new HashMap<>();
        for(Config.Entry<?> entry : config.entries()) {
            String name = forcedName != null ? forcedName : entry.path.substring(0, entry.path.lastIndexOf('.'));
            Category category = byName.get(name);
            if(category == null) {
                category = new Category(name, config, new ArrayList<>());
                byName.put(name, category);
                categories.add(category);
            }
            category.entries.add(entry);
            values.put(entry, entry.get());
        }
    }

    private List<Page> buildPages() {
        int maxRows = Math.max(1, (height - TOP - 32) / ROW_HEIGHT);
        List<Page> pages = new ArrayList<>();

        for(Category category : categories) {
            List<List<Config.Entry<?>>> rows = new ArrayList<>();
            List<Config.Entry<?>> open = null;
            for(Config.Entry<?> entry : category.entries) {
                if(isHalfWidth(entry)) {
                    if(open == null) {
                        open = new ArrayList<>();
                        rows.add(open);
                        open.add(entry);
                    }
                    else {
                        open.add(entry);
                        open = null;
                    }
                }
                else {
                    open = null;
                    rows.add(List.of(entry));
                }
            }
            int total = (rows.size() + maxRows - 1) / maxRows;
            for(int i = 0; i < total; i++) {
                pages.add(new Page(category, i + 1, total, rows.subList(i * maxRows, Math.min(rows.size(), (i + 1) * maxRows))));
            }
        }
        return pages;
    }

    private static boolean isHalfWidth(Config.Entry<?> entry) {
        return entry instanceof Config.BoolEntry || entry instanceof Config.KeyEntry;
    }

    @Override
    protected void init() {
        List<Page> pages = buildPages();
        page = Math.max(0, Math.min(page, pages.size() - 1));
        Page current = pages.get(page);
        int left = (width - WIDTH) / 2;

        addLabel(title, 8);

        // Category selection
        addRenderableWidget(Button.builder(Component.literal("<"), bt -> changePage(-1, pages.size())).bounds(left, 20, 20, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), bt -> changePage(1, pages.size())).bounds(left + WIDTH - 20, 20, 20, 20).build());
        MutableComponent name = Component.translatable(KEY + "category." + current.category.name).withStyle(ChatFormatting.YELLOW);
        if(current.total > 1) name.append(" (" + current.number + "/" + current.total + ")");
        addLabel(name, 26);

        boolean editable = current.category.config != ConfigServer.CONFIG || ClientHooks.canEditServerConfig();
        if(!editable) addLabel(Component.translatable(KEY + "server_controlled").withStyle(ChatFormatting.RED), 45);

        int y = TOP;
        for(List<Config.Entry<?>> row : current.rows) {
            for(int i = 0; i < row.size(); i++) {
                addEntry(row.get(i), left + i * (WIDTH - COL_WIDTH), y, editable);
            }
            y += ROW_HEIGHT;
        }

        int bottom = height - 26;
        Button reset = Button.builder(Component.translatable("controls.reset"), bt -> reset(current)).bounds(left, bottom, 100, 20)
                .tooltip(Tooltip.create(Component.translatable(KEY + "reset.desc"))).build();
        reset.active = editable;
        addRenderableWidget(reset);
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, bt -> onClose()).bounds(left + 105, bottom, 100, 20).build());
        doneButton = Button.builder(CommonComponents.GUI_DONE, bt -> saveAndClose()).bounds(left + 210, bottom, 100, 20).build();
        doneButton.active = invalid.isEmpty();
        addRenderableWidget(doneButton);
    }

    private void addLabel(Component text, int y) {
        StringWidget label = new StringWidget(text, font);
        label.setPosition((width - label.getWidth()) / 2, y);
        addRenderableWidget(label);
    }

    private void addEntry(Config.Entry<?> entry, int x, int y, boolean editable) {
        AbstractWidget widget;
        if(entry instanceof Config.BoolEntry bool) {
            widget = Button.builder(boolLabel(bool), bt -> {
                values.put(bool, !(Boolean) values.get(bool));
                bt.setMessage(boolLabel(bool));
            }).bounds(x, y, COL_WIDTH, 20).build();
        }
        else if(entry instanceof Config.KeyEntry key) {
            widget = Button.builder(keyLabel(key), bt -> {
                waitingForKey = waitingForKey == key ? null : key;
                bt.setMessage(keyLabel(key));
            }).bounds(x, y, COL_WIDTH, 20).build();
        }
        else {
            StringWidget label = new StringWidget(entryName(entry), font);
            label.setPosition(x, y + 6);
            addRenderableWidget(label);

            int boxWidth = entry instanceof Config.IntEntry ? 90 : 170;
            EditBox box = new EditBox(font, x + WIDTH - boxWidth, y, boxWidth, 20, entryName(entry));
            box.setMaxLength(8192);
            box.setValue(texts.computeIfAbsent(entry, e -> toText(e, values.get(e))));
            box.setTextColor(invalid.contains(entry) ? COLOR_ERROR : COLOR_OK);
            box.setResponder(text -> {
                texts.put(entry, text);
                Object value = fromText(entry, text);
                if(value == null) invalid.add(entry);
                else {
                    invalid.remove(entry);
                    values.put(entry, value);
                }
                box.setTextColor(value == null ? COLOR_ERROR : COLOR_OK);
                if(doneButton != null) doneButton.active = invalid.isEmpty();
            });
            box.setEditable(editable);
            widget = box;
        }
        widget.active = editable;
        widget.setTooltip(Tooltip.create(entryDescription(entry)));
        addRenderableWidget(widget);
    }

    // --- Entry values ---

    private static MutableComponent entryName(Config.Entry<?> entry) {
        // All wands share their option names
        String path = entry.path.startsWith("wands.") ? "wand." + entry.path.substring(entry.path.lastIndexOf('.') + 1) : entry.path;
        return Component.translatable(KEY + path);
    }

    private static Component entryDescription(Config.Entry<?> entry) {
        String path = entry.path.startsWith("wands.") ? "wand." + entry.path.substring(entry.path.lastIndexOf('.') + 1) : entry.path;
        MutableComponent desc = Component.translatableWithFallback(KEY + path + ".desc", entry.comment);
        if(entry instanceof Config.IntEntry i) {
            desc.append("\n").append(Component.translatable(KEY + "default", i.def).withStyle(ChatFormatting.GRAY));
        }
        return desc;
    }

    private Component boolLabel(Config.BoolEntry entry) {
        boolean on = (Boolean) values.get(entry);
        return entryName(entry).append(": ").append((on ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF).copy()
                .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED));
    }

    private Component keyLabel(Config.KeyEntry entry) {
        MutableComponent label = entryName(entry).append(": ");
        if(waitingForKey == entry) return label.append(Component.literal("> ? <").withStyle(ChatFormatting.YELLOW));
        try {
            return label.append(InputConstants.getKey((String) values.get(entry)).getDisplayName());
        } catch(IllegalArgumentException e) {
            return label.append((String) values.get(entry));
        }
    }

    private static String toText(Config.Entry<?> entry, Object value) {
        return value instanceof List<?> list ? String.join(", ", list.stream().map(Object::toString).toList()) : value.toString();
    }

    /** Returns null if the text is not valid */
    private static Object fromText(Config.Entry<?> entry, String text) {
        if(entry instanceof Config.IntEntry i) {
            try {
                int value = Integer.parseInt(text.trim());
                return value >= i.min && value <= i.max ? value : null;
            } catch(NumberFormatException e) {
                return null;
            }
        }
        return Arrays.stream(text.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    // --- Actions ---

    private void changePage(int delta, int count) {
        page = Math.floorMod(page + delta, count);
        waitingForKey = null;
        rebuildWidgets();
    }

    private void reset(Page current) {
        for(List<Config.Entry<?>> row : current.rows) {
            for(Config.Entry<?> entry : row) {
                values.put(entry, entry.def);
                texts.remove(entry);
                invalid.remove(entry);
            }
        }
        waitingForKey = null;
        rebuildWidgets();
    }

    private void saveAndClose() {
        apply(ConfigClient.CONFIG);
        // The connection may have changed since the screen was opened
        if(ClientHooks.canEditServerConfig()) {
            apply(ConfigServer.CONFIG);
            ClientHooks.onServerConfigChanged();
        }
        RenderBlockPreview.reset();
        onClose();
    }

    @SuppressWarnings("unchecked")
    private void apply(Config config) {
        for(Config.Entry<?> entry : config.entries()) {
            // Unchanged lists keep their identity, see ReplacementRegistry
            if(!entry.get().equals(values.get(entry))) ((Config.Entry<Object>) entry).set(values.get(entry));
        }
        config.save();
    }

    @Override
    public void onClose() {
        ClientHooks.setScreen(parent);
    }

    /** Returns true if the key was used for the key binding */
    private boolean bindKey(InputConstants.Key key) {
        if(waitingForKey == null) return false;
        if(key.getValue() != InputConstants.KEY_ESCAPE && !key.equals(InputConstants.UNKNOWN)) {
            values.put(waitingForKey, key.getName());
        }
        waitingForKey = null;
        rebuildWidgets();
        return true;
    }

    @Override
    //#if MC >= 12109
    public boolean keyPressed(KeyEvent event) {
        return bindKey(InputConstants.getKey(event)) || super.keyPressed(event);
    }
    //#else
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return bindKey(InputConstants.getKey(keyCode, scanCode)) || super.keyPressed(keyCode, scanCode, modifiers);
    }
    //#endif
}
