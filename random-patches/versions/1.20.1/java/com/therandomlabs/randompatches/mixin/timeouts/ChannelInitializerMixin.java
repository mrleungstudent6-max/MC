package com.therandomlabs.randompatches.mixin.timeouts;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(targets = {"net.minecraft.network.Connection$1", "net.minecraft.server.network.ServerConnectionListener$1"})
public abstract class ChannelInitializerMixin {
	@ModifyArg(method = "initChannel(Lio/netty/channel/Channel;)V", remap = false,
			at = @At(value = "INVOKE", target = "Lio/netty/handler/timeout/ReadTimeoutHandler;<init>(I)V", remap = false))
	private int randompatches$readTimeout(int seconds) {
		return RandomPatches.config().connectionTimeouts.readTimeoutSeconds;
	}
}
