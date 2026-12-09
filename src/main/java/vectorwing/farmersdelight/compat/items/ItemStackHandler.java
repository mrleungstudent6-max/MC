package vectorwing.farmersdelight.compat.items;

import net.minecraft.core.NonNullList;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

/**
 * Stack-based item inventory with the classic NeoForge 1.21.1 {@code ItemStackHandler} API (live stacks,
 * {@code insertItem}/{@code extractItem} with a simulate flag), used internally by the block entities.
 * <p>
 * It is also a NeoForge 26.4 {@code ResourceHandler<ItemResource>} (via {@link ItemStacksResourceHandler}), so it can be
 * exposed directly through {@code Capabilities.Item.BLOCK}. Transactional inserts/extracts go through NeoForge's
 * snapshot journals; {@link #onContentsChanged(int)} runs once per changed slot when the root transaction commits.
 * Capacity and validity for transactional access are derived from {@link #getStackLimit} and {@link #isItemValid}.
 */
public class ItemStackHandler extends ItemStacksResourceHandler implements IItemHandlerModifiable
{
	public ItemStackHandler() {
		this(1);
	}

	public ItemStackHandler(int size) {
		super(size);
	}

	public void setSize(int size) {
		setStacks(NonNullList.withSize(size, ItemStack.EMPTY));
	}

	@Override
	public void setStackInSlot(int slot, ItemStack stack) {
		validateSlot(slot);
		this.stacks.set(slot, stack);
		onContentsChanged(slot);
	}

	@Override
	public int getSlots() {
		return stacks.size();
	}

	@Override
	public ItemStack getStackInSlot(int slot) {
		validateSlot(slot);
		return this.stacks.get(slot);
	}

	@Override
	public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
		if (stack.isEmpty()) return ItemStack.EMPTY;
		if (!isItemValid(slot, stack)) return stack;
		validateSlot(slot);

		ItemStack existing = this.stacks.get(slot);
		int limit = getStackLimit(slot, stack);

		if (!existing.isEmpty()) {
			if (!ItemStack.isSameItemSameComponents(stack, existing)) return stack;
			limit -= existing.getCount();
		}
		if (limit <= 0) return stack;

		boolean reachedLimit = stack.getCount() > limit;
		if (!simulate) {
			if (existing.isEmpty()) {
				this.stacks.set(slot, reachedLimit ? stack.copyWithCount(limit) : stack);
			} else {
				existing.grow(reachedLimit ? limit : stack.getCount());
			}
			onContentsChanged(slot);
		}
		return reachedLimit ? stack.copyWithCount(stack.getCount() - limit) : ItemStack.EMPTY;
	}

	@Override
	public ItemStack extractItem(int slot, int amount, boolean simulate) {
		if (amount == 0) return ItemStack.EMPTY;
		validateSlot(slot);

		ItemStack existing = this.stacks.get(slot);
		if (existing.isEmpty()) return ItemStack.EMPTY;

		int toExtract = Math.min(amount, existing.getMaxStackSize());
		if (existing.getCount() <= toExtract) {
			if (!simulate) {
				this.stacks.set(slot, ItemStack.EMPTY);
				onContentsChanged(slot);
				return existing;
			}
			return existing.copy();
		}
		if (!simulate) {
			this.stacks.set(slot, existing.copyWithCount(existing.getCount() - toExtract));
			onContentsChanged(slot);
		}
		return existing.copyWithCount(toExtract);
	}

	@Override
	public int getSlotLimit(int slot) {
		return 64;
	}

	/** Maximum count of the given stack in the given slot (NeoForge ItemStackHandler semantics). */
	protected int getStackLimit(int slot, ItemStack stack) {
		return Math.min(getSlotLimit(slot), stack.getMaxStackSize());
	}

	@Override
	public boolean isItemValid(int slot, ItemStack stack) {
		return true;
	}

	protected void validateSlot(int slot) {
		if (slot < 0 || slot >= stacks.size())
			throw new RuntimeException("Slot " + slot + " not in valid range - [0," + stacks.size() + ")");
	}

	protected void onContentsChanged(int slot) {
	}

	// ---- ResourceHandler<ItemResource> bridge (transactional access, e.g. hoppers and pipes) ----

	@Override
	public boolean isValid(int index, ItemResource resource) {
		return resource.isEmpty() || isItemValid(index, resource.toStack());
	}

	@Override
	protected int getCapacity(int index, ItemResource resource) {
		return resource.isEmpty() ? getSlotLimit(index) : getStackLimit(index, resource.toStack());
	}

	@Override
	protected void onContentsChanged(int index, ItemStack previousContents) {
		onContentsChanged(index);
	}

	// ---- Persistence (vanilla "Items" list format, unchanged from previous versions) ----

	/** Writes this inventory under the vanilla "Items" list of the given output. */
	public void save(ValueOutput output) {
		ContainerHelper.saveAllItems(output, this.stacks, true);
	}

	public void load(ValueInput input) {
		NonNullList<ItemStack> loaded = NonNullList.withSize(this.stacks.size(), ItemStack.EMPTY);
		ContainerHelper.loadAllItems(input, loaded);
		setStacks(loaded);
	}
}
