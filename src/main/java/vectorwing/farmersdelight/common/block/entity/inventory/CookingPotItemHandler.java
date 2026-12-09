package vectorwing.farmersdelight.common.block.entity.inventory;

import net.minecraft.core.Direction;
import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

/**
 * Side-restricted view of the cooking pot inventory, exposed through {@code Capabilities.Item.BLOCK}.
 * <p>
 * From the top (or with no side), only the ingredient slots (0-5) can be inserted into and extracted from.
 * From any other side, only the container slot (7) accepts insertion and only the meal output slot (8) can be extracted.
 * All slots remain visible (same as upstream's IItemHandler-based capability).
 */
public class CookingPotItemHandler extends DelegatingResourceHandler<ItemResource>
{
	private static final int SLOTS_INPUT = 6;
	private static final int SLOT_CONTAINER_INPUT = 7;
	private static final int SLOT_MEAL_OUTPUT = 8;
	private final boolean top;

	public CookingPotItemHandler(ResourceHandler<ItemResource> itemHandler, @Nullable Direction side) {
		super(itemHandler);
		this.top = side == null || side == Direction.UP;
	}

	private boolean canInsert(int slot) {
		return top ? slot < SLOTS_INPUT : slot == SLOT_CONTAINER_INPUT;
	}

	private boolean canExtract(int slot) {
		return top ? slot < SLOTS_INPUT : slot == SLOT_MEAL_OUTPUT;
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
		return canInsert(index) ? super.insert(index, resource, amount, transaction) : 0;
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
		return canExtract(index) ? super.extract(index, resource, amount, transaction) : 0;
	}

	// DelegatingResourceHandler forwards the non-indexed variants straight to the delegate, which would bypass the
	// side restrictions; route them through the indexed (filtered) methods instead.

	@Override
	public int insert(ItemResource resource, int amount, TransactionContext transaction) {
		TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
		int inserted = 0;
		int size = size();
		for (int index = 0; index < size && inserted < amount; index++) {
			inserted += insert(index, resource, amount - inserted, transaction);
		}
		return inserted;
	}

	@Override
	public int extract(ItemResource resource, int amount, TransactionContext transaction) {
		TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
		int extracted = 0;
		int size = size();
		for (int index = 0; index < size && extracted < amount; index++) {
			extracted += extract(index, resource, amount - extracted, transaction);
		}
		return extracted;
	}
}
