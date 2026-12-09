package vectorwing.farmersdelight.compat.items;

import net.minecraft.world.item.ItemStack;

/**
 * Slot-based ItemStack inventory view (the NeoForge 1.21.1 {@code IItemHandler} API, which NeoForge 26.4 replaced with
 * {@code ResourceHandler<ItemResource>}). Kept for internal block entity / menu / recipe code; external access goes
 * through {@code Capabilities.Item.BLOCK}, see {@code BlockEntityCapabilities}.
 */
public interface IItemHandler
{
	int getSlots();

	ItemStack getStackInSlot(int slot);

	ItemStack insertItem(int slot, ItemStack stack, boolean simulate);

	ItemStack extractItem(int slot, int amount, boolean simulate);

	int getSlotLimit(int slot);

	boolean isItemValid(int slot, ItemStack stack);
}
