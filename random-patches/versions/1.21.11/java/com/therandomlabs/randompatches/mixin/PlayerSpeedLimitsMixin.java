package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class PlayerSpeedLimitsMixin {
	@ModifyConstant(method = "handleMovePlayer", constant = @Constant(floatValue = 100.0F))
	private float randompatches$defaultSpeed(float speed) {
		return RandomPatches.config().playerSpeedLimits.defaultMaxSpeed;
	}

	@ModifyConstant(method = "handleMovePlayer", constant = @Constant(floatValue = 300.0F))
	private float randompatches$elytraSpeed(float speed) {
		return RandomPatches.config().playerSpeedLimits.maxElytraSpeed;
	}

	@ModifyConstant(method = "handleMoveVehicle", constant = @Constant(doubleValue = 100.0))
	private double randompatches$vehicleSpeed(double speed) {
		return RandomPatches.config().playerSpeedLimits.maxVehicleSpeed;
	}
}
