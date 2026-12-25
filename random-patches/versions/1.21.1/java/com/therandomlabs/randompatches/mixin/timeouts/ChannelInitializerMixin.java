package com.therandomlabs.randompatches.mixin.timeouts;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;


/** Client connections and server connections. */
@Mixin(targets = {"net.minecraft.network.Connection$1", "net.minecraft.server.network.ServerConnectionListener$1"})
public abstract class ChannelInitializerMixin {
	@ModifyArg(method = "initChannel(Lio/netty/channel/Channel;)V", at = @At(value = "INVOKE", target = "Lio/netty/handler/timeout/ReadTimeoutHandler;<init>(I)V", remap = false))
	private int randompatches$readTimeout(int timeout) {
		return RandomPatches.config().connectionTimeouts.readTimeoutSeconds;
	}
}
