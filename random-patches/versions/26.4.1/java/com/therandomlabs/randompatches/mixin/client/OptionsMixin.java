package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.client.RPKeys;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Options.class)
public abstract class OptionsMixin {
	@Shadow @Final @Mutable public KeyMapping[] keyMappings;

	@Inject(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;load()V"))
	private void randompatches$addKeys(CallbackInfo info) {
		keyMappings = RPKeys.add(keyMappings);
	}

	/** The framerate limit is the only option with the range 1 to 26 (times 10). */
	@Redirect(method = "<init>", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/OptionInstance$IntRange;xmap(Ljava/util/function/IntFunction;Ljava/util/function/ToIntFunction;Z)Lnet/minecraft/client/OptionInstance$SliderableValueSet;"))
	private OptionInstance.SliderableValueSet<Object> randompatches$framerateStep(OptionInstance.IntRange range, IntFunction<Object> to, ToIntFunction<Object> from, boolean discrete) {
		int step = RandomPatches.config().client.framerateLimitSliderStepSize;
		if (range.minInclusive() != 1 || range.maxInclusive() != 26 || step == 10) return range.xmap(to, from, discrete);
		int first = (10 + step - 1) / step, last = (260 + step - 1) / step;
		return new OptionInstance.IntRange(first, last)
				.xmap(value -> Math.min(260, value * step), value -> (Integer) value >= 260 ? last : Math.max(first, (Integer) value / step), discrete);
	}
}
