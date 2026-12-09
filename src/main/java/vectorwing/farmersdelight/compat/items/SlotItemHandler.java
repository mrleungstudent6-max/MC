package vectorwing.farmersdelight.compat.items;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** A menu slot backed by an IItemHandler. */
public class SlotItemHandler extends Slot
{
	private static final Container EMPTY = new SimpleContainer(0);
	private final IItemHandler handler;
	private final int index;

	public SlotItemHandler(IItemHandler handler, int index, int x, int y) {
		super(EMPTY, index, x, y, Section.CONTAINER);
		this.handler = handler;
		this.index = index;
	}

	public IItemHandler getItemHandler() {
		return handler;
	}

	@Override
	public boolean mayPlace(ItemStack stack) {
		return !stack.isEmpty() && handler.isItemValid(index, stack);
	}

	@Override
	public ItemStack getItem() {
		return handler.getStackInSlot(index);
	}

	@Override
	public void set(ItemStack stack) {
		if (handler instanceof IItemHandlerModifiable modifiable) modifiable.setStackInSlot(index, stack);
		this.setChanged();
	}

	@Override
	public void setByPlayer(ItemStack stack, ItemStack previous) {
		set(stack);
	}

	@Override
	public void onQuickCraft(ItemStack newItem, ItemStack oldItem) {
	}

	@Override
	public int getMaxStackSize() {
		return handler.getSlotLimit(index);
	}

	@Override
	public boolean mayPickup(Player player) {
		return !handler.extractItem(index, 1, true).isEmpty();
	}

	@Override
	public ItemStack remove(int amount) {
		return handler.extractItem(index, amount, false);
	}
}
