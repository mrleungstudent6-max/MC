package vectorwing.farmersdelight.common.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.advancement.CuttingBoardTrigger;

/**
 * Advancement criterion triggers. Registered eagerly in {@code BuiltInRegistries.TRIGGER_TYPES} when this class loads.
 */
public class ModAdvancements
{
	public static final CuttingBoardTrigger USE_CUTTING_BOARD = Registry.register(BuiltInRegistries.TRIGGER_TYPES,
			Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "use_cutting_board"), new CuttingBoardTrigger());

	public static void init() {
		// Class-loading this class registers the triggers above.
	}
}
