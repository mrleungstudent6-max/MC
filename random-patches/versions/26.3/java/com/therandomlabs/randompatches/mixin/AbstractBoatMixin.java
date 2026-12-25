package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractBoat.class)
public abstract class AbstractBoatMixin {
	@Shadow
	private AbstractBoat.Status status;

	@Inject(method = "tick", at = @At("TAIL"))
	private void randompatches$buoyancy(CallbackInfo info) {
		if (status != AbstractBoat.Status.UNDER_FLOWING_WATER) return;
		AbstractBoat boat = (AbstractBoat) (Object) this;
		// 0.0007 cancels the vanilla value
		boat.setDeltaMovement(boat.getDeltaMovement().add(0, 0.0007 + RandomPatches.config().misc.boatBuoyancyUnderFlowingWater, 0));
	}

	@ModifyConstant(method = {"tick", "interact"}, constant = @Constant(floatValue = 60))
	private float randompatches$ejectionDelay(float delay) {
		int ticks = RandomPatches.config().misc.underwaterBoatPassengerEjectionDelayTicks;
		return ticks == -1 ? Float.MAX_VALUE : ticks;
	}

	/** Vanilla only resets the fall distance here. */
	@Inject(method = "checkFallDamage", at = @At("HEAD"))
	private void randompatches$fallDamage(double movedY, boolean onGround, BlockState state, BlockPos pos, CallbackInfo info) {
		AbstractBoat boat = (AbstractBoat) (Object) this;
		if (!onGround || boat.fallDistance <= 3 || boat.isPassenger() || !(boat.level() instanceof ServerLevel level)
				|| !RandomPatches.config().miscBugFixes.fixBoatFallDamage) return;
		double distance = boat.fallDistance;
		boat.resetFallDistance();
		boat.causeFallDamage(distance, 1, boat.damageSources().fall()); // passengers
		boat.hurtServer(level, boat.damageSources().fall(), (float) (distance - 3));
	}
}
