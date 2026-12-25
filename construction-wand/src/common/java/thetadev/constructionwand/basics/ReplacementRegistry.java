package thetadev.constructionwand.basics;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import thetadev.constructionwand.ConstructionWand;
import thetadev.constructionwand.config.ConfigServer;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ReplacementRegistry
{
    private record Cache(List<String> source, List<Set<Item>> sets) {}

    private static volatile Cache cache;

    /** Rebuilt whenever the config value changes (config screen or server sync). */
    private static List<Set<Item>> sets() {
        List<String> source = ConfigServer.SIMILAR_BLOCKS.get();
        Cache c = cache;
        if(c == null || c.source != source) {
            c = new Cache(source, build(source));
            cache = c;
        }
        return c.sets;
    }

    private static List<Set<Item>> build(List<String> source) {
        List<Set<Item>> replacements = new ArrayList<>();
        for(String key : source) {
            Set<Item> set = new HashSet<>();

            for(String id : key.split(";")) {
                Identifier loc = Identifier.tryParse(id.trim());
                Item item = loc == null ? null : BuiltInRegistries.ITEM.getOptional(loc).orElse(null);
                if(item == null || item == Items.AIR) {
                    ConstructionWand.LOGGER.warn("Replacement Registry: Could not find item " + id);
                    continue;
                }
                set.add(item);
            }
            if(!set.isEmpty()) replacements.add(set);
        }
        return replacements;
    }

    public static Set<Item> getMatchingSet(Item item) {
        HashSet<Item> res = new HashSet<>();

        for(Set<Item> set : sets()) {
            if(set.contains(item)) res.addAll(set);
        }
        res.remove(item);
        return res;
    }

    public static boolean matchBlocks(Block b1, Block b2) {
        if(b1 == b2) return true;
        if(b1 == Blocks.AIR || b2 == Blocks.AIR) return false;

        for(Set<Item> set : sets()) {
            if(set.contains(b1.asItem()) && set.contains(b2.asItem())) return true;
        }
        return false;
    }
}
