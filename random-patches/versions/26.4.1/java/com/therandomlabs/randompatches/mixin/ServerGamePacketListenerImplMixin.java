package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {
	@ModifyConstant(method = "handlePlayerPositionChange", constant = @Constant(floatValue = 100))
	private float randompatches$maxSpeed(float speed) {
		return RandomPatches.config().playerSpeedLimits.defaultMaxSpeed;
	}

	@ModifyConstant(method = "handlePlayerPositionChange", constant = @Constant(floatValue = 300))
	private float randompatches$maxElytraSpeed(float speed) {
		return RandomPatches.config().playerSpeedLimits.maxElytraSpeed;
	}

	@ModifyConstant(method = "handleMoveVehicle", constant = @Constant(doubleValue = 100))
	private double randompatches$maxVehicleSpeed(double speed) {
		return RandomPatches.config().playerSpeedLimits.maxVehicleSpeed;
	}
}
