package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;

@Mixin(WalkNodeEvaluator.class)
public abstract class WalkNodeEvaluatorMixin {
	@Inject(method = "getPathTypeOfMob", at = @At("RETURN"), cancellable = true)
	private void randompatches$crossRails(CallbackInfoReturnable<PathType> info) {
		if (info.getReturnValue() == PathType.UNPASSABLE_RAIL && RandomPatches.config().miscBugFixes.fixMobsNotCrossingRails) {
			info.setReturnValue(PathType.RAIL);
		}
	}
}
