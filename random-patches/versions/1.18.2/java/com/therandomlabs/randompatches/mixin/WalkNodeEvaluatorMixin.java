package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WalkNodeEvaluator.class)
public abstract class WalkNodeEvaluatorMixin {
	@Inject(method = "getBlockPathType(Lnet/minecraft/world/level/BlockGetter;IIILnet/minecraft/world/entity/Mob;IIIZZ)Lnet/minecraft/world/level/pathfinder/BlockPathTypes;", at = @At("RETURN"), cancellable = true)
	private void randompatches$crossRails(BlockGetter level, int x, int y, int z, Mob mob, int width, int height, int depth, boolean openDoors, boolean passDoors, CallbackInfoReturnable<BlockPathTypes> info) {
		if (info.getReturnValue() == BlockPathTypes.UNPASSABLE_RAIL && RandomPatches.config().miscBugFixes.fixMobsNotCrossingRails) info.setReturnValue(BlockPathTypes.RAIL);
	}
}
