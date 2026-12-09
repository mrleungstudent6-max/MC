package vectorwing.farmersdelight.common.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.core.dispenser.DispenseBehavior;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vectorwing.farmersdelight.common.block.entity.dispenser.CuttingBoardDispenseBehavior;

import java.util.List;

/** Lets any item in a dispenser facing a cutting board act on it (the behaviour passes if no cutting board is in front). */
@Mixin(DispenserBlock.class)
public abstract class CuttingBoardDispenserMixin
{
	@Inject(method = "getDispenseMethods", at = @At("RETURN"), cancellable = true)
	private void farmersdelight$prependCuttingBoard(ServerLevel level, ItemStack stack, CallbackInfoReturnable<List<DispenseBehavior>> cir) {
		cir.setReturnValue(CuttingBoardDispenseBehavior.prependTo(cir.getReturnValue()));
	}
}
