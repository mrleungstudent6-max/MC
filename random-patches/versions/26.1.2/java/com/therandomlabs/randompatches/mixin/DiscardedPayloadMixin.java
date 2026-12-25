package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.network.protocol.common.custom.DiscardedPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(DiscardedPayload.class)
public abstract class DiscardedPayloadMixin {
	/** 32767 is the limit for packets of the client; the other direction allows 1048576. */
	@ModifyVariable(method = "codec", at = @At("HEAD"), argsOnly = true)
	private static int randompatches$maxSize(int size) {
		return size == 32767 ? RandomPatches.config().packetSizeLimits.maxClientCustomPayloadPacketSize : size;
	}
}
