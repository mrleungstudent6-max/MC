package vectorwing.farmersdelight.common;

import vectorwing.farmersdelight.common.event.CommonEvents;
import vectorwing.farmersdelight.common.registry.ModChestLootTables;
import vectorwing.farmersdelight.common.registry.ModLootModifiers;

/**
 * Workstream D entry point (events/config): loads the config first, then registers the loot modifier registry and
 * drop hook, the chest loot injection and the default-component (soup) hooks. Idempotent.
 * <p>
 * Item/block callbacks (cake slicing, cutting board tool carving, dog food, horse feed) are registered by their owners
 * ({@code ItemEvents}, {@code CuttingBoardBlock.ToolCarvingEvent}) and are intentionally not duplicated here.
 */
public final class EventsInit
{
	private static boolean initialized = false;

	private EventsInit() {
	}

	public static synchronized void init() {
		if (initialized) return;
		initialized = true;
		ConfigLoader.load();
		ModLootModifiers.register();
		ModChestLootTables.register();
		CommonEvents.register();
	}
}
