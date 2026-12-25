package com.therandomlabs.randompatches.mixin.timeouts;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** The anonymous channel initializers of client and server. */
@Mixin(targets = {"net.minecraft.network.Connection$1", "net.minecraft.server.network.ServerConnectionListener$1"})
public abstract class ReadTimeoutMixin {
	@ModifyConstant(method = "initChannel(Lio/netty/channel/Channel;)V", constant = @Constant(intValue = 30), remap = false)
	private int randompatches$readTimeout(int seconds) {
		return RandomPatches.config().connectionTimeouts.readTimeoutSeconds;
	}
}
