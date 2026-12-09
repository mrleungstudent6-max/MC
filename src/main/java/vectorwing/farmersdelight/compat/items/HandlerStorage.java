package vectorwing.farmersdelight.compat.items;

import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedSlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapters from the internal item-handler types to the Fabric Transfer API (replaces NeoForge item capabilities).
 */
public final class HandlerStorage
{
	private HandlerStorage() {
	}

	/**
	 * One {@link HandlerSlotStorage} per slot of the handler.
	 */
	public static List<HandlerSlotStorage> slots(IItemHandlerModifiable handler, Runnable onCommit) {
		List<HandlerSlotStorage> slots = new ArrayList<>(handler.getSlots());
		for (int i = 0; i < handler.getSlots(); i++) {
			slots.add(new HandlerSlotStorage(handler, i, onCommit));
		}
		return List.copyOf(slots);
	}

	/**
	 * A slotted storage covering every slot of the handler.
	 */
	public static SlottedStorage<ItemVariant> of(IItemHandlerModifiable handler, Runnable onCommit) {
		List<SingleSlotStorage<ItemVariant>> parts = new ArrayList<>(slots(handler, onCommit));
		return new CombinedSlottedStorage<>(parts);
	}
}
