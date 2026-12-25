package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import com.therandomlabs.randompatches.client.KeyBindingHandler;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import org.apache.commons.lang3.ArrayUtils;

@Mixin(Options.class)
public abstract class OptionsMixin {
	@Shadow
	@Final
	@Mutable
	public KeyMapping[] keyMappings;

	@Inject(method = "load", at = @At("HEAD"))
	private void randompatches$addKeys(CallbackInfo info) {
		for (KeyMapping key : KeyBindingHandler.keys()) {
			if (!ArrayUtils.contains(keyMappings, key)) keyMappings = ArrayUtils.add(keyMappings, key);
		}
	}

	// The framerate slider: the last value is always 260 = unlimited

	@Unique
	private static int randompatches$step() {
		return RandomPatches.config().client.framerateLimitSliderStepSize;
	}

	@Unique
	private static int randompatches$min() {
		return (10 + randompatches$step() - 1) / randompatches$step();
	}

	@Unique
	private static int randompatches$max() {
		return Math.max(randompatches$min(), (260 + randompatches$step() - 1) / randompatches$step());
	}

	@ModifyArg(method = "<init>", index = 0, slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=options.framerateLimit")),
			at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/OptionInstance$IntRange;<init>(II)V"))
	private int randompatches$minValue(int min) {
		return randompatches$min();
	}

	@ModifyArg(method = "<init>", index = 1, slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=options.framerateLimit")),
			at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/OptionInstance$IntRange;<init>(II)V"))
	private int randompatches$maxValue(int max) {
		return randompatches$max();
	}

	@ModifyArg(method = "<init>", index = 0, slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=options.framerateLimit")),
			at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/OptionInstance$IntRange;xmap(Ljava/util/function/IntFunction;Ljava/util/function/ToIntFunction;)Lnet/minecraft/client/OptionInstance$SliderableValueSet;"))
	private IntFunction<Integer> randompatches$toFramerate(IntFunction<Integer> function) {
		int step = randompatches$step();
		return i -> Math.min(i * step, 260);
	}

	@ModifyArg(method = "<init>", index = 1, slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=options.framerateLimit")),
			at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/OptionInstance$IntRange;xmap(Ljava/util/function/IntFunction;Ljava/util/function/ToIntFunction;)Lnet/minecraft/client/OptionInstance$SliderableValueSet;"))
	private ToIntFunction<Integer> randompatches$fromFramerate(ToIntFunction<Integer> function) {
		int step = randompatches$step(), min = randompatches$min(), max = randompatches$max();
		return value -> value >= 260 ? max : Math.max(min, value / step);
	}
}
