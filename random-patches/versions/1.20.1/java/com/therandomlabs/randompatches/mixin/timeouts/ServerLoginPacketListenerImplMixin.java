package com.therandomlabs.randompatches.mixin.timeouts;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(ServerLoginPacketListenerImpl.class)
public abstract class ServerLoginPacketListenerImplMixin {
	@ModifyConstant(method = "tick", constant = @Constant(intValue = 600))
	private int randompatches$loginTimeout(int ticks) {
		return RandomPatches.config().connectionTimeouts.loginTimeoutTicks;
	}
}
