package thetadev.constructionwand.items;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
//#if MC < 12102
import net.minecraft.world.item.Tiers;
//#endif
import net.minecraft.world.item.crafting.RecipeSerializer;
import thetadev.constructionwand.ConstructionWand;
import thetadev.constructionwand.config.ConfigServer;
import thetadev.constructionwand.crafting.RecipeWandUpgrade;
import thetadev.constructionwand.items.core.ItemCoreAngel;
import thetadev.constructionwand.items.core.ItemCoreDestruction;
import thetadev.constructionwand.items.wand.ItemWandBasic;
import thetadev.constructionwand.items.wand.ItemWandInfinity;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class ModItems
{
    // Wands
    public static Item WAND_STONE;
    public static Item WAND_IRON;
    public static Item WAND_DIAMOND;
    public static Item WAND_INFINITY;

    // Cores
    public static Item CORE_ANGEL;
    public static Item CORE_DESTRUCTION;

    public static List<Item> wands() {
        return List.of(WAND_STONE, WAND_IRON, WAND_DIAMOND, WAND_INFINITY);
    }

    public static List<Item> cores() {
        return List.of(CORE_ANGEL, CORE_DESTRUCTION);
    }

    /** Called by the loader once the item registry is open */
    public static void registerItems(BiConsumer<Identifier, Item> registry) {
        //#if MC >= 12102
        WAND_STONE = register(registry, "stone_wand", p -> new ItemWandBasic(p.repairable(ItemTags.STONE_TOOL_MATERIALS), ConfigServer.STONE));
        WAND_IRON = register(registry, "iron_wand", p -> new ItemWandBasic(p.repairable(ItemTags.IRON_TOOL_MATERIALS), ConfigServer.IRON));
        WAND_DIAMOND = register(registry, "diamond_wand", p -> new ItemWandBasic(p.repairable(ItemTags.DIAMOND_TOOL_MATERIALS), ConfigServer.DIAMOND));
        //#else
        WAND_STONE = register(registry, "stone_wand", p -> new ItemWandBasic(p, ConfigServer.STONE, Tiers.STONE));
        WAND_IRON = register(registry, "iron_wand", p -> new ItemWandBasic(p, ConfigServer.IRON, Tiers.IRON));
        WAND_DIAMOND = register(registry, "diamond_wand", p -> new ItemWandBasic(p, ConfigServer.DIAMOND, Tiers.DIAMOND));
        //#endif
        WAND_INFINITY = register(registry, "infinity_wand", ItemWandInfinity::new);

        CORE_ANGEL = register(registry, "core_angel", p -> new ItemCoreAngel(p.stacksTo(1)));
        CORE_DESTRUCTION = register(registry, "core_destruction", p -> new ItemCoreDestruction(p.stacksTo(1)));
    }

    private static Item register(BiConsumer<Identifier, Item> registry, String name, Function<Item.Properties, Item> factory) {
        Identifier id = ConstructionWand.loc(name);
        Item.Properties properties = new Item.Properties();
        //#if MC >= 12102
        properties.setId(ResourceKey.create(Registries.ITEM, id));
        //#endif
        Item item = factory.apply(properties);
        registry.accept(id, item);
        return item;
    }

    public static void registerRecipeSerializers(BiConsumer<Identifier, RecipeSerializer<?>> registry) {
        registry.accept(ConstructionWand.loc("wand_upgrade"), RecipeWandUpgrade.SERIALIZER);
    }
}
