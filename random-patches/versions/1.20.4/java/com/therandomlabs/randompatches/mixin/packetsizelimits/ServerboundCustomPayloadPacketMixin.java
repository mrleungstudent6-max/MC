package com.therandomlabs.randompatches.mixin.packetsizelimits;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(ServerboundCustomPayloadPacket.class)
public abstract class ServerboundCustomPayloadPacketMixin {
	@ModifyConstant(method = "readUnknownPayload", constant = @Constant(intValue = Short.MAX_VALUE))
	private static int randompatches$maxPayloadSize(int size) {
		return RandomPatches.config().packetSizeLimits.maxClientCustomPayloadPacketSize;
	}

	@ModifyConstant(method = "readUnknownPayload",
			constant = @Constant(stringValue = "Payload may not be larger than 32767 bytes"))
	private static String randompatches$tooLargeMessage(String message) {
		return "Payload may not be larger than " + RandomPatches.config().packetSizeLimits.maxClientCustomPayloadPacketSize + " bytes";
	}
}
