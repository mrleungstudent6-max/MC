package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(Options.class)
public abstract class OptionsMixin {
	@Redirect(method = "<init>", slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=options.framerateLimit")), at = @At(value = "INVOKE", ordinal = 0,
			target = "Lnet/minecraft/client/OptionInstance$IntRange;xmap(Ljava/util/function/IntFunction;Ljava/util/function/ToIntFunction;Z)Lnet/minecraft/client/OptionInstance$SliderableValueSet;"))
	private OptionInstance.SliderableValueSet<?> randompatches$framerateStep(OptionInstance.IntRange range, IntFunction<?> to, ToIntFunction<?> from, boolean immediately) {
		int step = RandomPatches.config().client.framerateLimitSliderStepSize;
		int last = (260 + step - 1) / step;
		return new OptionInstance.IntRange(Math.min(Math.max(1, 10 / step), last - 1), last)
				.xmap(value -> Math.max(10, Math.min(value * step, 260)), (Integer value) -> value >= 260 ? last : value / step, immediately);
	}
}
