package vectorwing.farmersdelight.compat.items;

import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.item.base.SingleStackStorage;
import net.minecraft.world.item.ItemStack;

/**
 * Fabric Transfer API view of one slot of an {@link IItemHandlerModifiable}.
 * Transaction rollback is handled by {@link SingleStackStorage} snapshots. For {@link ItemStackHandler}s, writes made
 * inside a transaction bypass {@code onContentsChanged} (no block updates for simulated or aborted transfers); the
 * handler's {@code onContentsChanged} runs once when the transaction commits, followed by {@code onCommit}.
 */
public class HandlerSlotStorage extends SingleStackStorage
{
	private final IItemHandlerModifiable handler;
	private final int slot;
	private final Runnable onCommit;

	public HandlerSlotStorage(IItemHandlerModifiable handler, int slot, Runnable onCommit) {
		this.handler = handler;
		this.slot = slot;
		this.onCommit = onCommit;
	}

	public int getSlotIndex() {
		return slot;
	}

	@Override
	protected ItemStack getStack() {
		return handler.getStackInSlot(slot);
	}

	@Override
	protected void setStack(ItemStack stack) {
		if (handler instanceof ItemStackHandler stackHandler) {
			stackHandler.validateSlot(slot);
			stackHandler.stacks.set(slot, stack);
		} else {
			handler.setStackInSlot(slot, stack);
		}
	}

	@Override
	protected boolean canInsert(ItemVariant itemVariant) {
		return handler.isItemValid(slot, itemVariant.toStack());
	}

	@Override
	protected int getCapacity(ItemVariant itemVariant) {
		return Math.min(handler.getSlotLimit(slot), itemVariant.toStack().getMaxStackSize());
	}

	@Override
	protected void onFinalCommit() {
		if (handler instanceof ItemStackHandler stackHandler) {
			stackHandler.onContentsChanged(slot);
		}
		onCommit.run();
	}
}
