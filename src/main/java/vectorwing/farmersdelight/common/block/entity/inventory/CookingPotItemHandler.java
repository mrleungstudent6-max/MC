package vectorwing.farmersdelight.common.block.entity.inventory;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import vectorwing.farmersdelight.compat.items.IItemHandler;

import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.FilteringStorage;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import vectorwing.farmersdelight.compat.items.HandlerSlotStorage;

import java.util.List;

public class CookingPotItemHandler implements IItemHandler
{
	private static final int SLOTS_INPUT = 6;
	private static final int SLOT_CONTAINER_INPUT = 7;
	private static final int SLOT_MEAL_OUTPUT = 8;
	private final IItemHandler itemHandler;
	private final Direction side;

	public CookingPotItemHandler(IItemHandler itemHandler, @Nullable Direction side) {
		this.itemHandler = itemHandler;
		this.side = side;
	}

	@Override
	public boolean isItemValid(int slot, @NonNull ItemStack stack) {
		return itemHandler.isItemValid(slot, stack);
	}

	@Override
	public int getSlots() {
		return itemHandler.getSlots();
	}

	@Override
	@NonNull
	public ItemStack getStackInSlot(int slot) {
		return itemHandler.getStackInSlot(slot);
	}

	@Override
	@NonNull
	public ItemStack insertItem(int slot, @NonNull ItemStack stack, boolean simulate) {
		if (side == null || side.equals(Direction.UP)) {
			return slot < SLOTS_INPUT ? itemHandler.insertItem(slot, stack, simulate) : stack;
		} else {
			return slot == SLOT_CONTAINER_INPUT ? itemHandler.insertItem(slot, stack, simulate) : stack;
		}
	}

	@Override
	@NonNull
	public ItemStack extractItem(int slot, int amount, boolean simulate) {
		if (side == null || side.equals(Direction.UP)) {
			return slot < SLOTS_INPUT ? itemHandler.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
		} else {
			return slot == SLOT_MEAL_OUTPUT ? itemHandler.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
		}
	}

	/**
	 * Fabric Transfer API equivalent of this handler's sided rules (replaces the NeoForge capability):
	 * from the top (or no side), ingredient slots 0-5 can be inserted and extracted;
	 * from any other side, only the container slot (7) accepts insertion and only the meal output slot (8) can be extracted.
	 *
	 * @param slots one storage per pot slot, in slot order (see {@code HandlerStorage#slots})
	 */
	public static Storage<ItemVariant> createStorage(List<HandlerSlotStorage> slots, @Nullable Direction side) {
		if (side == null || side.equals(Direction.UP)) {
			return new CombinedStorage<>(slots.subList(0, SLOTS_INPUT));
		}
		return new CombinedStorage<>(List.of(
				FilteringStorage.insertOnlyOf(slots.get(SLOT_CONTAINER_INPUT)),
				FilteringStorage.extractOnlyOf(slots.get(SLOT_MEAL_OUTPUT))));
	}

	@Override
	public int getSlotLimit(int slot) {
		return itemHandler.getSlotLimit(slot);
	}
}
