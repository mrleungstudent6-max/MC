package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.nbt.NbtAccounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** The default quota is the limit for tags in packets. */
@Mixin(NbtAccounter.class)
public abstract class NbtAccounterMixin {
	@ModifyConstant(method = "defaultQuota", constant = @Constant(longValue = 2097152))
	private static long randompatches$maxSize(long size) {
		return RandomPatches.config().packetSizeLimits.maxNBTCompoundTagPacketSize;
	}
}
