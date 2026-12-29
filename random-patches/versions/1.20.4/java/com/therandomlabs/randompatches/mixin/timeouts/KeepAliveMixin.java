package com.therandomlabs.randompatches.mixin.timeouts;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;

@Mixin(ServerCommonPacketListenerImpl.class)
public abstract class KeepAliveMixin {
	@Shadow
	private long keepAliveTime;

	@ModifyConstant(method = "keepConnectionAlive", constant = @Constant(longValue = 15000L))
	private long randompatches$interval(long interval) {
		return RandomPatches.config().connectionTimeouts.keepAlivePacketIntervalSeconds * 1000L;
	}

	/** Vanilla disconnects as soon as the next packet would be due. */
	@Redirect(method = "keepConnectionAlive", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/server/network/ServerCommonPacketListenerImpl;disconnect(Lnet/minecraft/network/chat/Component;)V"))
	private void randompatches$timeout(ServerCommonPacketListenerImpl listener, Component reason) {
		if (Util.getMillis() - keepAliveTime >= RandomPatches.config().connectionTimeouts.keepAliveTimeoutSeconds * 1000L) listener.disconnect(reason);
	}
}
