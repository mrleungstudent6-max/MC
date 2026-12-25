package com.therandomlabs.randompatches.mixin.packetsizelimits;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.network.CompressionDecoder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(CompressionDecoder.class)
public abstract class CompressionDecoderMixin {
	@ModifyConstant(method = "decode", constant = @Constant(intValue = 8388608), remap = false)
	private int randompatches$maxSize(int size) {
		return RandomPatches.config().packetSizeLimits.maxCompressedPacketSize;
	}
}
