package thetadev.constructionwand.forge;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import thetadev.constructionwand.api.IContainerHandler;
import thetadev.constructionwand.basics.WandUtil;

/** Modded containers that expose their content with Forge's item handler capability */
public class HandlerCapability implements IContainerHandler
{
    private static IItemHandler find(ItemStack inventoryStack) {
        return inventoryStack == null || inventoryStack.isEmpty() ? null
                : inventoryStack.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
    }

    @Override
    public boolean matches(Player player, ItemStack itemStack, ItemStack inventoryStack) {
        return find(inventoryStack) != null;
    }

    @Override
    public int countItems(Player player, ItemStack itemStack, ItemStack inventoryStack) {
        IItemHandler handler = find(inventoryStack);
        if(handler == null) return 0;

        int total = 0;
        for(int i = 0; i < handler.getSlots(); i++) {
            ItemStack containerStack = handler.getStackInSlot(i);
            if(WandUtil.stackEquals(itemStack, containerStack)) total += Math.max(0, containerStack.getCount());
        }
        return total;
    }

    @Override
    public int useItems(Player player, ItemStack itemStack, ItemStack inventoryStack, int count) {
        IItemHandler handler = find(inventoryStack);
        if(handler == null) return count;

        for(int i = 0; i < handler.getSlots() && count > 0; i++) {
            if(WandUtil.stackEquals(itemStack, handler.getStackInSlot(i))) count -= handler.extractItem(i, count, false).getCount();
        }
        return count;
    }
}
