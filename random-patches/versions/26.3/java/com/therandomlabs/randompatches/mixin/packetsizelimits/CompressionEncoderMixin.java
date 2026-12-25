package com.therandomlabs.randompatches.mixin.packetsizelimits;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.network.CompressionEncoder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Vanilla also refuses to send packets above the limit. */
@Mixin(CompressionEncoder.class)
public abstract class CompressionEncoderMixin {
	@ModifyConstant(method = "encode", constant = @Constant(intValue = 8388608))
	private int randompatches$maxSize(int size) {
		return RandomPatches.config().packetSizeLimits.maxCompressedPacketSize;
	}
}
