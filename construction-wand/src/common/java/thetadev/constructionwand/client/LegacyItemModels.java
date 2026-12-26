//#if MC < 12104
package thetadev.constructionwand.client;

import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import thetadev.constructionwand.ConstructionWand;
import thetadev.constructionwand.basics.option.WandOptions;
import thetadev.constructionwand.items.ModItems;
import thetadev.constructionwand.items.wand.ItemWand;

/** Core overlay of the wands. Newer versions do this in assets/constructionwand/items/*.json */
public final class LegacyItemModels
{
    private LegacyItemModels() {
    }

    public static void registerProperties() {
        for(Item item : ModItems.wands()) {
            ItemProperties.register(item, ConstructionWand.loc("using_core"),
                    (stack, world, entity, n) -> coreColor(stack) > -1 ? 1 : 0);
        }
    }

    public static int getColor(ItemStack stack, int layer) {
        int color = layer == 1 ? coreColor(stack) : -1;
        return color > -1 ? 0xFF000000 | color : -1;
    }

    private static int coreColor(ItemStack stack) {
        return stack.getItem() instanceof ItemWand ? new WandOptions(stack).cores.get().getColor() : -1;
    }
}
//#endif
