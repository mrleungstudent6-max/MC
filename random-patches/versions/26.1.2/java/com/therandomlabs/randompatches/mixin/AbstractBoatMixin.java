package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(AbstractBoat.class)
public abstract class AbstractBoatMixin {
	@ModifyConstant(method = "floatBoat", constant = @Constant(doubleValue = -7.0E-4))
	private double randompatches$buoyancyUnderFlowingWater(double buoyancy) {
		return RandomPatches.config().misc.boatBuoyancyUnderFlowingWater;
	}

	@ModifyConstant(method = {"tick", "interact"}, constant = @Constant(floatValue = 60))
	private float randompatches$ejectionDelay(float delay) {
		int ticks = RandomPatches.config().misc.underwaterBoatPassengerEjectionDelayTicks;
		return ticks == -1 ? Float.MAX_VALUE : ticks;
	}
}
