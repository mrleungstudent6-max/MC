package vectorwing.farmersdelight.client_shared;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

/**
 * Shared (common source set) tooltip data for the cooking pot item. The client renders it through
 * vectorwing.farmersdelight.client.gui.CookingPotTooltip (registered with ClientTooltipComponentCallback).
 */
public record CookingPotTooltipComponent(ItemStack mealStack) implements TooltipComponent
{
}
