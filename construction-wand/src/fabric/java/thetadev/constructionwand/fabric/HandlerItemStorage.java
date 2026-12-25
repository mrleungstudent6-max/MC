package thetadev.constructionwand.fabric;

import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.item.PlayerInventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import thetadev.constructionwand.api.IContainerHandler;

/** Modded containers that expose their content with the Fabric transfer API */
public class HandlerItemStorage implements IContainerHandler
{
    private static Storage<ItemVariant> find(Player player, ItemStack inventoryStack) {
        if(inventoryStack == null || inventoryStack.isEmpty()) return null;
        Inventory inventory = player.getInventory();
        for(int i = 0; i < inventory.getContainerSize(); i++) {
            if(inventory.getItem(i) == inventoryStack) {
                ContainerItemContext context = ContainerItemContext.ofPlayerSlot(player, PlayerInventoryStorage.of(inventory).getSlot(i));
                return context.find(ItemStorage.ITEM);
            }
        }
        return null;
    }

    @Override
    public boolean matches(Player player, ItemStack itemStack, ItemStack inventoryStack) {
        return find(player, inventoryStack) != null;
    }

    @Override
    public int countItems(Player player, ItemStack itemStack, ItemStack inventoryStack) {
        Storage<ItemVariant> storage = find(player, inventoryStack);
        if(storage == null) return 0;

        ItemVariant variant = ItemVariant.of(itemStack);
        long total = 0;
        for(StorageView<ItemVariant> view : storage) {
            if(!view.isResourceBlank() && view.getResource().equals(variant)) total += view.getAmount();
        }
        return (int) Math.min(total, Integer.MAX_VALUE);
    }

    @Override
    public int useItems(Player player, ItemStack itemStack, ItemStack inventoryStack, int count) {
        Storage<ItemVariant> storage = find(player, inventoryStack);
        if(storage == null) return count;

        try(Transaction transaction = Transaction.openOuter()) {
            long extracted = storage.extract(ItemVariant.of(itemStack), count, transaction);
            transaction.commit();
            return count - (int) extracted;
        }
    }
}
