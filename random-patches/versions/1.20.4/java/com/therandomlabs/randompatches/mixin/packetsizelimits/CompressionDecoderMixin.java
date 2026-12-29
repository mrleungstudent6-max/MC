package com.therandomlabs.randompatches.mixin.packetsizelimits;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.network.CompressionDecoder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Checked is the size after decompression. */
@Mixin(CompressionDecoder.class)
public abstract class CompressionDecoderMixin {
	@ModifyConstant(method = "decode", constant = @Constant(intValue = 0x800000), remap = false)
	private int randompatches$maxPacketSize(int size) {
		return RandomPatches.config().packetSizeLimits.maxCompressedPacketSize;
	}
}
