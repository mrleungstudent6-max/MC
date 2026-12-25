package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WalkNodeEvaluator.class)
public abstract class WalkNodeEvaluatorMixin {
	@Inject(method = "getPathTypeOfMob", at = @At("RETURN"), cancellable = true)
	private void randompatches$crossRails(PathfindingContext context, int x, int y, int z, Mob mob, CallbackInfoReturnable<PathType> info) {
		if (info.getReturnValue() == PathType.UNPASSABLE_RAIL && RandomPatches.config().miscBugFixes.fixMobsNotCrossingRails) info.setReturnValue(PathType.RAIL);
	}
}
