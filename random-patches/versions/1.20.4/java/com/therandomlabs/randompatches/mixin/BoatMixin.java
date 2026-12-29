package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.world.entity.vehicle.Boat;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Boat.class)
public abstract class BoatMixin {
	@Shadow private Boat.Status status;

	@ModifyConstant(method = "floatBoat", constant = @Constant(doubleValue = -7.0E-4))
	private double randompatches$buoyancy(double buoyancy) {
		return RandomPatches.config().misc.boatBuoyancyUnderFlowingWater;
	}

	@ModifyConstant(method = {"tick", "interact"}, constant = @Constant(floatValue = 60))
	private float randompatches$ejectionDelay(float ticks) {
		int delay = RandomPatches.config().misc.underwaterBoatPassengerEjectionDelayTicks;
		return delay < 0 ? Float.MAX_VALUE : delay;
	}

	@Redirect(method = "checkFallDamage", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD,
			target = "Lnet/minecraft/world/entity/vehicle/Boat;status:Lnet/minecraft/world/entity/vehicle/Boat$Status;"))
	private Boat.Status randompatches$takeFallDamage(Boat boat) {
		return RandomPatches.config().miscBugFixes.fixBoatFallDamage ? Boat.Status.ON_LAND : status;
	}
}
