package com.therandomlabs.randompatches.mixin.packetsizelimits;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.network.protocol.common.custom.DiscardedPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(DiscardedPayload.class)
public abstract class DiscardedPayloadMixin {
	/** Client to server packets are the ones with this limit. */
	@ModifyVariable(method = "codec", at = @At("HEAD"), argsOnly = true)
	private static int randompatches$maxSize(int size) {
		return size == Short.MAX_VALUE ? RandomPatches.config().packetSizeLimits.maxClientCustomPayloadPacketSize : size;
	}
}
