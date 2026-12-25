package dev.muon.bmcpalegardenpatcher;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Loader- and version-independent remap tables, copied from upstream.
 * Runs during class transformation, so it must not touch any Minecraft class.
 */
public final class Remapper {
    public static final String MODID = "bmcpalegardenpatcher";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    /** namespace -> (path -> replacement "namespace:path") */
    private static final Map<String, Map<String, String[]>> REMAPS = new HashMap<>();

    static {
        if (BuildInfo.LEGACY_RULES) {
            legacyRules(Platform::modVersion);
        } else {
            modernRules(Platform::modVersion);
        }
        LOGGER.info("BMC Pale Garden Patcher: {} active namespace(s) {}", REMAPS.size(), REMAPS.keySet());
    }

    private Remapper() {
    }

    /** Forces the tables to load. */
    public static void init() {
    }

    /** Returns {namespace, path} of the replacement, or null when the id is left alone. */
    public static String[] remap(String namespace, String path) {
        Map<String, String[]> table = REMAPS.get(namespace);
        String[] target = table == null ? null : table.get(path);
        return target == null ? null : target.clone();
    }

    /** Rules of upstream's 1.20.1 branch (used for 1.18.2 - 1.20.1). */
    private static void legacyRules(Function<String, String> version) {
        // DTKUPD -> PALE GARDEN (only if dtkupd is NOT loaded)
        if (version.apply("dtkupd") == null) {
            Map<String, String> m = new HashMap<>();
            m.put("dtkupd:pale_garden", "palegarden:pale_garden");
            m.put("dtkupd:super_birch_biom", "minecraft:birch_forest");
            m.put("dtkupd:pale_oak_log", "palegarden:pale_log");
            m.put("dtkupd:syruped_pale_oak_log", "palegarden:pale_log");
            m.put("dtkupd:stripped_oak_wood_log", "palegarden:pale_log");
            m.put("dtkupd:pale_oak_wood", "palegarden:pale_wood");
            m.put("dtkupd:stripped_pale_oak_wood", "palegarden:pale_wood");
            m.put("dtkupd:pale_oak_leaves", "palegarden:pale_leaves");
            m.put("dtkupd:pale_heart", "palegarden:creaking_heart");
            m.put("dtkupd:pale_heart_active", "palegarden:creaking_heart");
            m.put("dtkupd:pale_oak_planks", "palegarden:pale_plank");
            m.put("dtkupd:pale_oak_button", "palegarden:pale_oak_button");
            m.put("dtkupd:pale_wood_door", "palegarden:pale_oak_door");
            m.put("dtkupd:pale_oak_fence", "palegarden:pale_oak_fence");
            m.put("dtkupd:pale_oak_fence_gate", "palegarden:pale_oak_fence_gate");
            m.put("dtkupd:pale_wood_trapdoor", "palegarden:pale_oak_trapdoor");
            m.put("dtkupd:pale_oak_stairs", "palegarden:pale_oak_stairs");
            m.put("dtkupd:pale_oak_slab", "palegarden:pale_oak_slab");
            m.put("dtkupd:pale_vine", "palegarden:pale_vine");
            m.put("dtkupd:pale_moss_carpet", "palegarden:pale_moss_carpet");
            m.put("dtkupd:pale_moss", "palegarden:pale_moss_block");
            m.put("dtkupd:green_birch_leaves", "minecraft:birch_leaves");
            register("dtkupd", m);
        }

        // PALE GARDEN -> VANILLA BACKPORT (only if palegarden is NOT loaded)
        if (version.apply("palegarden") == null) {
            Map<String, String> m = new HashMap<>();
            m.put("palegarden:pale_garden", "vanillabackport:pale_garden");
            m.put("palegarden:pale_log", "vanillabackport:pale_oak_log");
            m.put("palegarden:stripped_pale_log", "vanillabackport:stripped_pale_oak_log");
            m.put("palegarden:pale_wood", "vanillabackport:pale_oak_wood");
            m.put("palegarden:pale_leaves", "vanillabackport:pale_oak_leaves");
            m.put("palegarden:creaking_heart", "vanillabackport:creaking_heart");
            m.put("palegarden:pale_plank", "vanillabackport:pale_oak_planks");
            m.put("palegarden:pale_oak_button", "vanillabackport:pale_oak_button");
            m.put("palegarden:pale_oak_door", "vanillabackport:pale_oak_door");
            m.put("palegarden:pale_oak_fence", "vanillabackport:pale_oak_fence");
            m.put("palegarden:pale_oak_fence_gate", "vanillabackport:pale_oak_fence_gate");
            m.put("palegarden:pale_wood_trapdoor", "vanillabackport:pale_oak_trapdoor");
            m.put("palegarden:pale_oak_stairs", "vanillabackport:pale_oak_stairs");
            m.put("palegarden:pale_oak_slab", "vanillabackport:pale_oak_slab");
            m.put("palegarden:pale_vine", "vanillabackport:pale_hanging_moss");
            m.put("palegarden:pale_moss_carpet", "vanillabackport:pale_moss_carpet");
            m.put("palegarden:pale_moss_block", "vanillabackport:pale_moss_block");
            m.put("palegarden:resin_block", "vanillabackport:resin_block");
            m.put("palegarden:resin_bricks", "vanillabackport:resin_brick");
            m.put("palegarden:resin_bricks_slab", "vanillabackport:resin_brick_slab");
            m.put("palegarden:resin_brick_stairs", "vanillabackport:resin_brick_stairs");
            m.put("palegarden:resin_brick_wall", "vanillabackport:resin_brick_wall");
            m.put("palegarden:chiseled_resin_brick", "vanillabackport:chiseled_resin_bricks");
            m.put("palegarden:eye_blossom", "vanillabackport:closed_eyeblossom");
            m.put("palegarden:resin_clump", "vanillabackport:resin_clump");
            m.put("palegarden:resin_brick", "vanillabackport:resin_bricks");
            m.put("palegarden:creaking_spawn_egg", "vanillabackport:creaking_spawn_egg");
            m.put("palegarden:creaking", "vanillabackport:creaking");
            register("palegarden", m);
        }

        // BIOMES WE'VE GONE (typo fix - only if the mod IS loaded)
        if (version.apply("biomeswevegone") != null) {
            register("biomeswevegone", Map.of("biomeswevegone:skyrise_vale", "biomeswevegone:skyris_vale"));
        }
    }

    /** Rules of upstream's 1.21.1 branch (used for 1.21.1 and later). */
    private static void modernRules(Function<String, String> version) {
        // BIOMES WE'VE GONE (typo fix applied in 2.5.0)
        if (atLeast(version.apply("biomeswevegone"), 2, 5)) {
            register("biomeswevegone", Map.of("biomeswevegone:skyrise_vale", "biomeswevegone:skyris_vale"));
        }

        // WETLAND WHIMSY 1.x -> 2.0
        if (atLeast(version.apply("wetland_whimsy"), 2, 0)) {
            Map<String, String> m = new HashMap<>();
            m.put("wetland_whimsy:limestone", "wetland_whimsy:lemonstone");
            m.put("wetland_whimsy:polished_limestone", "wetland_whimsy:polished_lemonstone");
            m.put("wetland_whimsy:limestone_bricks", "wetland_whimsy:lemonstone_bricks");
            m.put("wetland_whimsy:limestone_stairs", "wetland_whimsy:lemonstone_stairs");
            m.put("wetland_whimsy:polished_limestone_stairs", "wetland_whimsy:polished_lemonstone_stairs");
            m.put("wetland_whimsy:limestone_brick_stairs", "wetland_whimsy:lemonstone_brick_stairs");
            m.put("wetland_whimsy:limestone_slab", "wetland_whimsy:lemonstone_slab");
            m.put("wetland_whimsy:polished_limestone_slab", "wetland_whimsy:polished_lemonstone_slab");
            m.put("wetland_whimsy:limestone_brick_slab", "wetland_whimsy:lemonstone_brick_slab");
            m.put("wetland_whimsy:limestone_wall", "wetland_whimsy:lemonstone_wall");
            m.put("wetland_whimsy:polished_limestone_wall", "wetland_whimsy:polished_lemonstone_wall");
            m.put("wetland_whimsy:limestone_brick_wall", "wetland_whimsy:lemonstone_brick_wall");
            m.put("wetland_whimsy:limestone_pillar", "wetland_whimsy:lemonstone_pillar");
            m.put("wetland_whimsy:limestone_brazier", "wetland_whimsy:lemonstone_brazier");
            m.put("wetland_whimsy:limestone_blob_swamp", "wetland_whimsy:lemonstone_blob_swamp");
            m.put("wetland_whimsy:limestone_blob_marsh", "wetland_whimsy:lemonstone_blob_marsh");
            m.put("wetland_whimsy:blemish", "wetland_whimsy:filth");
            m.put("wetland_whimsy:blemish_spawn_egg", "wetland_whimsy:filth_spawn_egg");
            m.put("wetland_whimsy:blemish_rod", "wetland_whimsy:filth_rod");
            m.put("wetland_whimsy:bloodcap_mushroom", "wetland_whimsy:fellcap_mushroom");
            m.put("wetland_whimsy:bloodcap_mushroom_block", "wetland_whimsy:fellcap_mushroom_block");
            m.put("wetland_whimsy:potted_bloodcap_mushroom", "wetland_whimsy:potted_fellcap_mushroom");
            m.put("wetland_whimsy:bloodcap_spores", "wetland_whimsy:fellcap_spores");
            m.put("wetland_whimsy:bloodcap_surface", "wetland_whimsy:fellcap_surface");
            m.put("wetland_whimsy:bloodcap_immune", "wetland_whimsy:fellcap_immune");
            m.put("wetland_whimsy:bloodcap_patch", "wetland_whimsy:fellcap_patch");
            m.put("wetland_whimsy:bloodcap_patch_surface", "wetland_whimsy:fellcap_patch_surface");
            m.put("wetland_whimsy:huge_bloodcap_mushroom", "wetland_whimsy:huge_fellcap_mushroom");
            m.put("wetland_whimsy:disc", "wetland_whimsy:music_disc_nuke_the_swamps");
            m.put("wetland_whimsy:swamp_spider", "wetland_whimsy:infected_spider");
            m.put("wetland_whimsy:swamp_spider_spawn_egg", "wetland_whimsy:infected_spider_spawn_egg");
            m.put("wetland_whimsy:swamp_spider_sheared", "wetland_whimsy:infected_spider_sheared");
            m.put("wetland_whimsy:swamp_spider_shearing", "wetland_whimsy:infected_spider_shearing");
            register("wetland_whimsy", m);
        }
    }

    private static void register(String namespace, Map<String, String> ids) {
        Map<String, String[]> table = new HashMap<>();
        ids.forEach((from, to) -> {
            String[] target = to.split(":", 2);
            // The createUntrusted hook of 1.21+ can only replace the path.
            if (!BuildInfo.LEGACY_RULES && !target[0].equals(namespace)) {
                throw new IllegalStateException("Cross-namespace remap is not supported here: " + from);
            }
            table.put(from.substring(namespace.length() + 1), target);
        });
        REMAPS.put(namespace, table);
    }

    /** Compares the leading major.minor of a version; "1.21.1-2.5.0" style prefixes are skipped. */
    static boolean atLeast(String version, int major, int minor) {
        if (version == null) return false;
        String v = version.startsWith(BuildInfo.MINECRAFT + "-") ? version.substring(BuildInfo.MINECRAFT.length() + 1) : version;
        String[] parts = v.split("[^0-9]+");
        try {
            int a = Integer.parseInt(parts[0]);
            int b = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
            return a > major || a == major && b >= minor;
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            LOGGER.warn("Cannot read version '{}', skipping its remaps", version);
            return false;
        }
    }
}
