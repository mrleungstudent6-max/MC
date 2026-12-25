package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class KeepAliveMixin {
	@Shadow private long keepAliveTime;

	@ModifyConstant(method = "tick", constant = @Constant(longValue = 15000))
	private long randompatches$interval(long interval) {
		return RandomPatches.config().connectionTimeouts.keepAlivePacketIntervalSeconds * 1000L;
	}

	/** Vanilla disconnects a player as soon as the next packet is due. */
	@Redirect(method = "tick", slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=disconnect.timeout")),
			at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;disconnect(Lnet/minecraft/network/chat/Component;)V"))
	private void randompatches$timeout(ServerGamePacketListenerImpl listener, Component reason) {
		if (Util.getMillis() - keepAliveTime >= RandomPatches.config().connectionTimeouts.keepAliveTimeoutSeconds * 1000L) listener.disconnect(reason);
	}
}
