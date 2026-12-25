package com.therandomlabs.randompatches.mixin.packetsizelimits;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.network.protocol.common.custom.DiscardedPayload;

/** Unknown custom payloads; 32767 is the limit for those sent by clients. */
@Mixin(DiscardedPayload.class)
public abstract class DiscardedPayloadMixin {
	@ModifyVariable(method = "codec", at = @At("HEAD"), argsOnly = true)
	private static int randompatches$maxSize(int size) {
		return size == Short.MAX_VALUE ? RandomPatches.config().packetSizeLimits.maxClientCustomPayloadPacketSize : size;
	}
}
