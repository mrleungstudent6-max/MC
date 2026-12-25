package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractBoat.class)
public abstract class AbstractBoatMixin {
	@ModifyConstant(method = "floatBoat", constant = @Constant(doubleValue = -7.0E-4))
	private double randompatches$buoyancy(double speed) {
		return RandomPatches.config().misc.boatBuoyancyUnderFlowingWater;
	}

	@ModifyConstant(method = {"tick", "interact"}, constant = @Constant(floatValue = 60))
	private float randompatches$ejectionDelay(float delay) {
		int ticks = RandomPatches.config().misc.underwaterBoatPassengerEjectionDelayTicks;
		return ticks == -1 ? Float.MAX_VALUE : ticks;
	}

	/** Like boats before the bug: a fall of more than 3 blocks hurts the passengers and breaks the boat. */
	@Inject(method = "checkFallDamage", at = @At("HEAD"))
	private void randompatches$fallDamage(double ya, boolean onGround, BlockState state, BlockPos pos, CallbackInfo info) {
		Entity boat = (Entity) (Object) this;
		if (!onGround || boat.fallDistance <= 3 || boat.isPassenger() || boat.isRemoved() || !RandomPatches.config().miscBugFixes.fixBoatFallDamage) return;
		if (!(boat.level() instanceof ServerLevel level)) return;
		double distance = boat.fallDistance;
		boat.resetFallDistance();
		for (Entity passenger : new ArrayList<>(boat.getPassengers())) passenger.causeFallDamage(distance, 1, boat.damageSources().fall());
		((VehicleEntityInvoker) (VehicleEntity) boat).randompatches$destroy(level, boat.damageSources().fall());
	}
}
