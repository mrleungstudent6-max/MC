package vectorwing.farmersdelight.client.mixin;

import net.minecraft.client.gui.screens.recipebook.GhostSlots;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** GhostSlots#setInput / #setResult are protected (package-level for vanilla's recipe book components). */
@Mixin(GhostSlots.class)
public interface GhostSlotsInvoker
{
	@Invoker("setInput")
	void farmersdelight$setInput(Slot slot, ContextMap context, SlotDisplay contents);

	@Invoker("setResult")
	void farmersdelight$setResult(Slot slot, ContextMap context, SlotDisplay contents);
}
