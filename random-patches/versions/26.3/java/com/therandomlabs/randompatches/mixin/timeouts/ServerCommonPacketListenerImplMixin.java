package com.therandomlabs.randompatches.mixin.timeouts;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(ServerCommonPacketListenerImpl.class)
public abstract class ServerCommonPacketListenerImplMixin {
	@Shadow
	private boolean keepAlivePending;

	/** Vanilla uses one number for both: a packet is sent after it, and an answer has to arrive within it. */
	@ModifyConstant(method = "keepConnectionAlive", constant = @Constant(longValue = 15000L))
	private long randompatches$keepAlive(long interval) {
		return 1000L * (keepAlivePending ? RandomPatches.config().connectionTimeouts.keepAliveTimeoutSeconds
				: RandomPatches.config().connectionTimeouts.keepAlivePacketIntervalSeconds);
	}
}
