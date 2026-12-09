package vectorwing.farmersdelight.common.registry;

import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import vectorwing.farmersdelight.compat.DeferredRegister;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.block.entity.container.CookingPotMenu;

import java.util.function.Supplier;

public class ModMenuTypes
{
	public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(Registries.MENU, FarmersDelight.MODID);

	/**
	 * Fabric extended menu type: the server sends the pot's {@link BlockPos} (from
	 * {@code CookingPotBlockEntity#getScreenOpeningData}) and the client menu looks the block entity up by it.
	 */
	public static final Supplier<MenuType<CookingPotMenu>> COOKING_POT = MENU_TYPES
			.register("cooking_pot", () -> IMenuTypeExtension.create((id, inv, buf) -> new CookingPotMenu(id, inv, buf.readBlockPos())));
}
