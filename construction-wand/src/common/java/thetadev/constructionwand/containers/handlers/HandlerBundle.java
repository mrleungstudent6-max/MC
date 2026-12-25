package thetadev.constructionwand.containers.handlers;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
//#if MC >= 260100
import net.minecraft.world.item.ItemStackTemplate;
//#endif
import net.minecraft.world.item.component.BundleContents;
import thetadev.constructionwand.api.IContainerHandler;
import thetadev.constructionwand.basics.WandUtil;

import java.util.ArrayList;
import java.util.List;

public class HandlerBundle implements IContainerHandler
{
    @Override
    public boolean matches(Player player, ItemStack itemStack, ItemStack inventoryStack) {
        return inventoryStack != null && inventoryStack.getCount() == 1 && inventoryStack.getItem() instanceof BundleItem;
    }

    @Override
    public int countItems(Player player, ItemStack itemStack, ItemStack inventoryStack) {
        int count = 0;
        for(ItemStack stack : getContents(inventoryStack)) {
            if(WandUtil.stackEquals(stack, itemStack)) count += stack.getCount();
        }
        return count;
    }

    @Override
    public int useItems(Player player, ItemStack itemStack, ItemStack inventoryStack, int count) {
        List<ItemStack> contents = getContents(inventoryStack);
        int left = count;

        for(ItemStack stack : contents) {
            if(left > 0 && WandUtil.stackEquals(stack, itemStack)) {
                int toTake = Math.min(left, stack.getCount());
                stack.shrink(toTake);
                left -= toTake;
            }
        }
        if(left != count) {
            contents.removeIf(ItemStack::isEmpty);
            //#if MC >= 260100
            inventoryStack.set(DataComponents.BUNDLE_CONTENTS, new BundleContents(contents.stream().map(ItemStackTemplate::fromNonEmptyStack).toList()));
            //#else
            inventoryStack.set(DataComponents.BUNDLE_CONTENTS, new BundleContents(contents));
            //#endif
            player.getInventory().setChanged();
        }
        return left;
    }

    /** Copies of all stacks */
    private static List<ItemStack> getContents(ItemStack bundle) {
        BundleContents contents = bundle.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
        List<ItemStack> res = new ArrayList<>();
        //#if MC >= 260100
        for(ItemStackTemplate item : contents.items()) res.add(item.create());
        //#else
        for(ItemStack item : contents.itemsCopy()) res.add(item);
        //#endif
        return res;
    }
}
