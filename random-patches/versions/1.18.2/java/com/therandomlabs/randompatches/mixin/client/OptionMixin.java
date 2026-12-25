package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.client.Option;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(Option.class)
public abstract class OptionMixin {
	@ModifyConstant(method = "<clinit>", constant = @Constant(floatValue = 10))
	private static float randompatches$framerateStep(float step) {
		return RandomPatches.config().client.framerateLimitSliderStepSize;
	}
}
