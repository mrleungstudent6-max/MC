package com.therandomlabs.randompatches.mixin;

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

	@ModifyConstant(method = "keepConnectionAlive", constant = @Constant(longValue = 15000))
	private long randompatches$keepAliveInterval(long interval) {
		return RandomPatches.config().connectionTimeouts.keepAlivePacketIntervalSeconds * 1000L;
	}

	/** Reached when the interval is over and the answer to the last packet is still missing. */
	@Redirect(method = "keepConnectionAlive", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/server/network/ServerCommonPacketListenerImpl;disconnect(Lnet/minecraft/network/chat/Component;)V"))
	private void randompatches$keepAliveTimeout(ServerCommonPacketListenerImpl listener, Component reason) {
		if (Util.getMillis() - keepAliveTime >= RandomPatches.config().connectionTimeouts.keepAliveTimeoutSeconds * 1000L) listener.disconnect(reason);
	}
}
