package vectorwing.farmersdelight.common;

import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import vectorwing.farmersdelight.common.block.entity.dispenser.CuttingBoardDispenseBehavior;
import vectorwing.farmersdelight.common.network.ModNetworking;
import vectorwing.farmersdelight.common.registry.ModAdvancements;
import vectorwing.farmersdelight.common.registry.ModBlockEntityTypes;
import vectorwing.farmersdelight.common.registry.ModMenuTypes;

/**
 * Workstream B entry point: block entity types, menu types, item transfer (Fabric Transfer API), dispenser behaviour
 * type, advancement triggers and network payloads. Must run after blocks are registered (ModBlocks) and before
 * registries freeze; call once from the common {@code onInitialize}.
 */
public final class BlockEntitiesInit
{
	private static boolean initialized = false;

	private BlockEntitiesInit() {
	}

	public static void init() {
		if (initialized) return;
		initialized = true;

		// 1. Registries (class-loading registers the entries; block entity types need ModBlocks to be loaded first).
		ModBlockEntityTypes.TILES.register();
		ModMenuTypes.MENU_TYPES.register();
		ModAdvancements.init();
		CuttingBoardDispenseBehavior.register();

		// 2. Item transfer (replaces NeoForge RegisterCapabilitiesEvent). Cabinets and baskets are vanilla Containers,
		// which Fabric's Transfer API already exposes to hoppers/pipes, so they need no registration.
		ItemStorage.SIDED.registerForBlockEntity((pot, direction) -> pot.getItemStorage(direction), ModBlockEntityTypes.COOKING_POT.get());
		ItemStorage.SIDED.registerForBlockEntity((board, direction) -> board.getStorage(direction), ModBlockEntityTypes.CUTTING_BOARD.get());

		// 3. Networking (payload types for both directions + server receivers).
		ModNetworking.register();
	}
}
