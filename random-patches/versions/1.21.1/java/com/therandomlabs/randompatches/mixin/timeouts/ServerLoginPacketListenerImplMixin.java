package com.therandomlabs.randompatches.mixin.timeouts;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;

@Mixin(ServerLoginPacketListenerImpl.class)
public abstract class ServerLoginPacketListenerImplMixin {
	@ModifyConstant(method = "tick", constant = @Constant(intValue = 600))
	private int randompatches$loginTimeout(int ticks) {
		return RandomPatches.config().connectionTimeouts.loginTimeoutTicks;
	}
}
