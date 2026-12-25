package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(Options.class)
public abstract class OptionsMixin {
	@Unique
	private static int randompatches$step() {
		return RandomPatches.config().client.framerateLimitSliderStepSize;
	}

	@ModifyArg(method = "<init>", index = 0, slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=options.framerateLimit")), at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/OptionInstance$IntRange;<init>(II)V"))
	private int randompatches$firstStep(int old) {
		return (10 + randompatches$step() - 1) / randompatches$step();
	}

	@ModifyArg(method = "<init>", index = 1, slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=options.framerateLimit")), at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/OptionInstance$IntRange;<init>(II)V"))
	private int randompatches$lastStep(int old) {
		return (260 + randompatches$step() - 1) / randompatches$step();
	}

	/** 260 means unlimited and has to stay the end of the slider. */
	@ModifyArg(method = "<init>", index = 0, slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=options.framerateLimit")), at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/OptionInstance$IntRange;xmap(Ljava/util/function/IntFunction;Ljava/util/function/ToIntFunction;Z)Lnet/minecraft/client/OptionInstance$SliderableValueSet;"))
	private IntFunction<Integer> randompatches$toLimit(IntFunction<Integer> old) {
		int step = randompatches$step();
		return i -> Math.min(i * step, 260);
	}

	@ModifyArg(method = "<init>", index = 1, slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=options.framerateLimit")), at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/OptionInstance$IntRange;xmap(Ljava/util/function/IntFunction;Ljava/util/function/ToIntFunction;Z)Lnet/minecraft/client/OptionInstance$SliderableValueSet;"))
	private ToIntFunction<Integer> randompatches$toStep(ToIntFunction<Integer> old) {
		int step = randompatches$step();
		return limit -> (limit + step - 1) / step;
	}
}
