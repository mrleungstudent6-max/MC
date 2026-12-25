package thetadev.constructionwand.neoforge;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
//#if MC >= 12109
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
//#else
import net.neoforged.neoforge.items.IItemHandler;
//#endif
import thetadev.constructionwand.api.IContainerHandler;
import thetadev.constructionwand.basics.WandUtil;

/** Modded containers that expose their content with NeoForge's item capability */
public class HandlerCapability implements IContainerHandler
{
    //#if MC >= 12109
    private static ResourceHandler<ItemResource> find(Player player, ItemStack inventoryStack) {
        if(inventoryStack == null || inventoryStack.isEmpty()) return null;
        Inventory inventory = player.getInventory();
        for(int i = 0; i < inventory.getContainerSize(); i++) {
            if(inventory.getItem(i) == inventoryStack) return ItemAccess.forPlayerSlot(player, i).getCapability(Capabilities.Item.ITEM);
        }
        return null;
    }

    @Override
    public int countItems(Player player, ItemStack itemStack, ItemStack inventoryStack) {
        ResourceHandler<ItemResource> handler = find(player, inventoryStack);
        if(handler == null) return 0;

        ItemResource resource = ItemResource.of(itemStack);
        long total = 0;
        for(int i = 0; i < handler.size(); i++) {
            if(handler.getResource(i).equals(resource)) total += handler.getAmountAsLong(i);
        }
        return (int) Math.min(total, Integer.MAX_VALUE);
    }

    @Override
    public int useItems(Player player, ItemStack itemStack, ItemStack inventoryStack, int count) {
        ResourceHandler<ItemResource> handler = find(player, inventoryStack);
        if(handler == null) return count;

        try(Transaction transaction = Transaction.openRoot()) {
            int extracted = handler.extract(ItemResource.of(itemStack), count, transaction);
            transaction.commit();
            return count - extracted;
        }
    }
    //#else
    private static IItemHandler find(Player player, ItemStack inventoryStack) {
        return inventoryStack == null || inventoryStack.isEmpty() ? null : inventoryStack.getCapability(Capabilities.ItemHandler.ITEM);
    }

    @Override
    public int countItems(Player player, ItemStack itemStack, ItemStack inventoryStack) {
        IItemHandler handler = find(player, inventoryStack);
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
        IItemHandler handler = find(player, inventoryStack);
        if(handler == null) return count;

        for(int i = 0; i < handler.getSlots() && count > 0; i++) {
            if(WandUtil.stackEquals(itemStack, handler.getStackInSlot(i))) count -= handler.extractItem(i, count, false).getCount();
        }
        return count;
    }
    //#endif

    @Override
    public boolean matches(Player player, ItemStack itemStack, ItemStack inventoryStack) {
        return find(player, inventoryStack) != null;
    }
}
