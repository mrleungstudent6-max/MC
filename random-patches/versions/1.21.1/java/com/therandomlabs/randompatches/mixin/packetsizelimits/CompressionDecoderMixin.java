package com.therandomlabs.randompatches.mixin.packetsizelimits;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.network.CompressionDecoder;

/** The limit of vanilla is 8 MiB in this version. */
@Mixin(CompressionDecoder.class)
public abstract class CompressionDecoderMixin {
	@ModifyConstant(method = "decode", constant = @Constant(intValue = 8388608))
	private int randompatches$maxSize(int size) {
		return RandomPatches.config().packetSizeLimits.maxCompressedPacketSize;
	}
}
