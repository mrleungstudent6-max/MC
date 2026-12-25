package com.therandomlabs.randompatches.mixin.timeouts;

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

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class KeepAliveMixin {
	@Shadow private long keepAliveTime;

	@ModifyConstant(method = "tick", constant = @Constant(longValue = 15000))
	private long randompatches$keepAliveInterval(long millis) {
		return RandomPatches.config().connectionTimeouts.keepAlivePacketIntervalSeconds * 1000L;
	}

	/** Called every tick once an interval has passed without an answer. */
	@Redirect(method = "tick", at = @At(value = "INVOKE", ordinal = 2,
			target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;disconnect(Lnet/minecraft/network/chat/Component;)V"))
	private void randompatches$keepAliveTimeout(ServerGamePacketListenerImpl listener, Component reason) {
		long timeout = RandomPatches.config().connectionTimeouts.keepAliveTimeoutSeconds * 1000L;
		if (Util.getMillis() - keepAliveTime >= timeout) listener.disconnect(reason);
	}
}
