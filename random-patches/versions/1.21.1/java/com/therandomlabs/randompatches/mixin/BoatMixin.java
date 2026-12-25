package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.world.entity.vehicle.Boat;

@Mixin(Boat.class)
public abstract class BoatMixin {
	@Shadow
	private Boat.Status status;

	@Inject(method = "tick", at = @At("TAIL"))
	private void randompatches$buoyancy(CallbackInfo info) {
		if (status != Boat.Status.UNDER_FLOWING_WATER) return;
		Boat boat = (Boat) (Object) this;
		boat.setDeltaMovement(boat.getDeltaMovement().add(0, 0.0007 + RandomPatches.config().misc.boatBuoyancyUnderFlowingWater, 0));
	}

	@ModifyConstant(method = {"tick", "interact"}, constant = @Constant(floatValue = 60.0F))
	private float randompatches$ejectionDelay(float delay) {
		int ticks = RandomPatches.config().misc.underwaterBoatPassengerEjectionDelayTicks;
		return ticks == -1 ? Float.MAX_VALUE : ticks;
	}

	@Redirect(method = "checkFallDamage", at = @At(value = "FIELD",
			target = "Lnet/minecraft/world/entity/vehicle/Boat;status:Lnet/minecraft/world/entity/vehicle/Boat$Status;"))
	private Boat.Status randompatches$fallDamage(Boat boat) {
		return RandomPatches.config().miscBugFixes.fixBoatFallDamage ? Boat.Status.ON_LAND : status;
	}
}
