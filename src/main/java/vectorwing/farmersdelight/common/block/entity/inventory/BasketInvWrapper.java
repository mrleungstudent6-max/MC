package vectorwing.farmersdelight.common.block.entity.inventory;

import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.RootCommitJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import vectorwing.farmersdelight.common.block.entity.Basket;

/**
 * Item capability for baskets: the vanilla container wrapper, plus upstream's rule that an external insertion into an
 * empty basket puts it on a short transfer cooldown (applied when the outermost transaction commits).
 */
public class BasketInvWrapper extends DelegatingResourceHandler<ItemResource>
{
	protected final Basket basket;
	private final RootCommitJournal cooldownJournal;

	public BasketInvWrapper(Basket basket) {
		super(VanillaContainerWrapper.of(basket));
		this.basket = basket;
		this.cooldownJournal = new RootCommitJournal(() -> {
			if (!basket.isOnCustomCooldown()) {
				basket.setCooldown(8);
			}
		});
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
		boolean wasEmpty = basket.isEmpty();
		int inserted = super.insert(index, resource, amount, transaction);
		if (wasEmpty && inserted > 0) {
			cooldownJournal.updateSnapshots(transaction);
		}
		return inserted;
	}

	@Override
	public int insert(ItemResource resource, int amount, TransactionContext transaction) {
		TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
		boolean wasEmpty = basket.isEmpty();
		int inserted = super.insert(resource, amount, transaction);
		if (wasEmpty && inserted > 0) {
			cooldownJournal.updateSnapshots(transaction);
		}
		return inserted;
	}
}
