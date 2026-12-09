package vectorwing.farmersdelight.common;

import vectorwing.farmersdelight.common.registry.ModConditionCodecs;
import vectorwing.farmersdelight.common.registry.ModLootFunctions;
import vectorwing.farmersdelight.common.registry.ModRecipeSerializers;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

/**
 * Workstream D entry point (recipes): recipe types, recipe book categories, recipe serializers,
 * resource condition types and loot function types. Idempotent.
 */
public final class CraftingInit
{
	private static boolean initialized = false;

	private CraftingInit() {
	}

	public static synchronized void init() {
		if (initialized) return;
		initialized = true;
		ModRecipeTypes.init();
		ModRecipeSerializers.init();
		ModLootFunctions.init();
		ModConditionCodecs.register();
	}
}
