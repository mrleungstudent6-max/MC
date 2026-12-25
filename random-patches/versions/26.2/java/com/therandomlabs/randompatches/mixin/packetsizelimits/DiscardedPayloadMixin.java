package com.therandomlabs.randompatches.mixin.packetsizelimits;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.network.protocol.common.custom.DiscardedPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(DiscardedPayload.class)
public abstract class DiscardedPayloadMixin {
	/** 32767 is the limit for payloads sent by clients; the other direction already allows 1 MiB. */
	@ModifyVariable(method = "codec", at = @At("HEAD"), argsOnly = true)
	private static int randompatches$maxSize(int size) {
		return size == Short.MAX_VALUE ? RandomPatches.config().packetSizeLimits.maxClientCustomPayloadPacketSize : size;
	}
}
