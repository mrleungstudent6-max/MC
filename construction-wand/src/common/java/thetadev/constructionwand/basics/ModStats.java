package thetadev.constructionwand.basics;

import net.minecraft.resources.Identifier;
import net.minecraft.stats.StatFormatter;
import net.minecraft.stats.Stats;
import thetadev.constructionwand.ConstructionWand;

import java.util.function.BiConsumer;

public class ModStats
{
    public static final Identifier USE_WAND = ConstructionWand.loc("use_wand");

    public static void register(BiConsumer<Identifier, Identifier> registry) {
        registry.accept(USE_WAND, USE_WAND);
    }

    /** Has to be called after registration, makes the stat show up in the statistics screen. */
    public static void init() {
        Stats.CUSTOM.get(USE_WAND, StatFormatter.DEFAULT);
    }
}
