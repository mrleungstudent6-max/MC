package com.therandomlabs.randompatches.mixin.timeouts;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerCommonPacketListenerImpl.class)
public abstract class ServerCommonPacketListenerImplMixin {
	@Shadow private long keepAliveTime;

	@ModifyConstant(method = "keepConnectionAlive", constant = @Constant(longValue = 15000L))
	private long randompatches$interval(long millis) {
		return RandomPatches.config().connectionTimeouts.keepAlivePacketIntervalSeconds * 1000L;
	}

	/** Vanilla uses the interval as the timeout as well. */
	@Redirect(method = "keepConnectionAlive", at = @At(value = "INVOKE", ordinal = 0,
			target = "Lnet/minecraft/server/network/ServerCommonPacketListenerImpl;disconnect(Lnet/minecraft/network/chat/Component;)V"))
	private void randompatches$timeout(ServerCommonPacketListenerImpl listener, Component reason) {
		if (Util.getMillis() - keepAliveTime >= RandomPatches.config().connectionTimeouts.keepAliveTimeoutSeconds * 1000L) listener.disconnect(reason);
	}
}
