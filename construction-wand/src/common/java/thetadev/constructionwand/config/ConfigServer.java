package thetadev.constructionwand.config;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Gameplay settings. Decided by the server and synced to clients on login. */
public final class ConfigServer
{
    public static final Config CONFIG = new Config("constructionwand-server.json");

    public static final Config.BoolEntry ENABLE_CONSTRUCTION = CONFIG.bool("features.ConstructionCore", true,
            "Allow building with the default construction core");
    public static final Config.BoolEntry ENABLE_ANGEL = CONFIG.bool("features.AngelCore", true,
            "Allow using the angel core");
    public static final Config.BoolEntry ENABLE_DESTRUCTION = CONFIG.bool("features.DestructionCore", true,
            "Allow using the destruction core");
    public static final Config.BoolEntry ENABLE_UNDO = CONFIG.bool("features.Undo", true,
            "Allow undoing wand operations");
    public static final Config.BoolEntry ENABLE_CONTAINERS = CONFIG.bool("features.Containers", true,
            "Take blocks from shulker boxes, bundles and other item containers in the inventory");
    public static final Config.BoolEntry ANGEL_FALLING = CONFIG.bool("features.AngelFalling", false,
            "Place blocks below you while falling > 10 blocks with angel core (Can be used to save you from drops/the void)");

    public static final Config.IntEntry LIMIT_CREATIVE = CONFIG.integer("misc.InfinityWandCreative", 2048, 1, Integer.MAX_VALUE,
            "Block limit for Infinity Wand used in creative mode");
    public static final Config.IntEntry MAX_RANGE = CONFIG.integer("misc.MaxRange", 100, 0, Integer.MAX_VALUE,
            "Maximum placement range (0: unlimited). Affects all wands and is meant for lag prevention, not game balancing.");
    public static final Config.IntEntry UNDO_HISTORY = CONFIG.integer("misc.UndoHistory", 3, 0, Integer.MAX_VALUE,
            "Number of operations that can be undone");
    public static final Config.ListEntry SIMILAR_BLOCKS = CONFIG.list("misc.SimilarBlocks", List.of(
                    "minecraft:dirt;minecraft:grass_block;minecraft:coarse_dirt;minecraft:podzol;minecraft:mycelium;minecraft:farmland;minecraft:dirt_path;minecraft:rooted_dirt"),
            "Blocks to treat equally when in Similar mode. Enter block IDs separated by ;");

    public static final Config.ListEntry TE_LIST = CONFIG.list("tileentity.TEList", List.of("chiselsandbits"),
            "White/Blacklist for Tile Entities. Allow/Prevent blocks with TEs from being placed by wand. You can either add block ids like minecraft:chest or mod ids like minecraft");
    public static final Config.BoolEntry TE_WHITELIST = CONFIG.bool("tileentity.TEWhitelist", false,
            "If set to TRUE, treat TEList as a whitelist, otherwise blacklist");

    private static final Map<String, WandProperties> WAND_PROPERTIES = new HashMap<>();

    public static final WandProperties STONE = new WandProperties("stone_wand", 131, 9, 0, 0, false);
    public static final WandProperties IRON = new WandProperties("iron_wand", 250, 27, 2, 9, true);
    public static final WandProperties DIAMOND = new WandProperties("diamond_wand", 1561, 128, 8, 25, true);
    public static final WandProperties INFINITY = new WandProperties("infinity_wand", 0, 1024, 16, 81, true);

    private ConfigServer() {
    }

    public static WandProperties getWandProperties(Item wand) {
        return WAND_PROPERTIES.getOrDefault(BuiltInRegistries.ITEM.getKey(wand).getPath(), STONE);
    }

    public static final class WandProperties
    {
        public final int defDurability;
        private final Config.IntEntry durability;
        private final Config.IntEntry limit;
        private final Config.IntEntry angel;
        private final Config.IntEntry destruction;
        private final Config.BoolEntry upgradeable;

        private WandProperties(String name, int defDurability, int defLimit, int defAngel, int defDestruction, boolean defUpgradeable) {
            this.defDurability = defDurability;
            String p = "wands." + name + ".";
            durability = defDurability > 0 ? CONFIG.integer(p + "durability", defDurability, 1, Integer.MAX_VALUE, "Wand durability") : null;
            limit = CONFIG.integer(p + "limit", defLimit, 1, Integer.MAX_VALUE, "Wand block limit");
            angel = CONFIG.integer(p + "angel", defAngel, 0, Integer.MAX_VALUE, "Max placement distance with angel core (0 to disable angel core)");
            destruction = CONFIG.integer(p + "destruction", defDestruction, 0, Integer.MAX_VALUE, "Wand destruction block limit (0 to disable destruction core)");
            upgradeable = CONFIG.bool(p + "upgradeable", defUpgradeable, "Allow wand upgrading by putting the wand together with a wand core in a crafting grid.");
            WAND_PROPERTIES.put(name, this);
        }

        public int getDurability() {
            return durability == null ? -1 : durability.get();
        }

        public int getLimit() {
            return ENABLE_CONSTRUCTION.get() ? limit.get() : 0;
        }

        public int getAngel() {
            return ENABLE_ANGEL.get() ? angel.get() : 0;
        }

        public int getDestruction() {
            return ENABLE_DESTRUCTION.get() ? destruction.get() : 0;
        }

        public boolean isUpgradeable() {
            return upgradeable.get();
        }
    }
}
