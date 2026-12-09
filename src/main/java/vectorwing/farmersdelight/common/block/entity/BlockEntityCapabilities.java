package vectorwing.farmersdelight.common.block.entity;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import vectorwing.farmersdelight.common.block.entity.inventory.BasketInvWrapper;
import vectorwing.farmersdelight.common.registry.ModBlockEntityTypes;

/**
 * Item capabilities ({@link Capabilities.Item#BLOCK}) for Farmer's Delight block entities.
 * NeoForge only registers vanilla's own container block entities, so modded containers (cabinets, baskets) are
 * registered here as well. Subscribe {@link #registerCapabilities} to the mod event bus.
 */
public final class BlockEntityCapabilities
{
	private BlockEntityCapabilities() {
	}

	public static void registerCapabilities(RegisterCapabilitiesEvent event) {
		event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntityTypes.COOKING_POT.get(),
				(pot, side) -> pot.getItemHandler(side));
		event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntityTypes.CUTTING_BOARD.get(),
				(board, side) -> board.getItemHandler(side));
		event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntityTypes.CABINET.get(),
				(cabinet, side) -> VanillaContainerWrapper.of(cabinet));
		event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntityTypes.BASKET.get(),
				(basket, side) -> new BasketInvWrapper(basket));
	}
}
