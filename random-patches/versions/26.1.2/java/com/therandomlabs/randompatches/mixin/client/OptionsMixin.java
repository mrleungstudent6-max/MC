package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.client.KeyBindings;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Options.class)
public abstract class OptionsMixin {
	@Shadow
	@Final
	@Mutable
	public KeyMapping[] keyMappings;

	/** Before the keys are read from options.txt. */
	@Inject(method = "load()V", at = @At("HEAD"))
	private void randompatches$addKeys(CallbackInfo info) {
		keyMappings = KeyBindings.addTo(keyMappings);
	}

	// The slider of the framerate limit: 1 to 26, times 10
	@ModifyArg(method = "<init>", slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=options.framerateLimit")), at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance$IntRange;<init>(II)V", ordinal = 0), index = 0)
	private static int randompatches$minFramerate(int min) {
		return Math.max(1, (10 + randompatches$step() - 1) / randompatches$step());
	}

	@ModifyArg(method = "<init>", slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=options.framerateLimit")), at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance$IntRange;<init>(II)V", ordinal = 0), index = 1)
	private static int randompatches$maxFramerate(int max) {
		return Math.max(randompatches$minFramerate(0), (260 + randompatches$step() - 1) / randompatches$step());
	}

	@ModifyArg(method = "<init>", slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=options.framerateLimit")), at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance$IntRange;xmap(Ljava/util/function/IntFunction;Ljava/util/function/ToIntFunction;Z)Lnet/minecraft/client/OptionInstance$SliderableValueSet;", ordinal = 0), index = 0)
	private static IntFunction<Integer> randompatches$toFramerate(IntFunction<Integer> original) {
		int step = randompatches$step();
		return value -> Math.max(10, Math.min(260, value * step));
	}

	@ModifyArg(method = "<init>", slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=options.framerateLimit")), at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance$IntRange;xmap(Ljava/util/function/IntFunction;Ljava/util/function/ToIntFunction;Z)Lnet/minecraft/client/OptionInstance$SliderableValueSet;", ordinal = 0), index = 1)
	private static ToIntFunction<Integer> randompatches$fromFramerate(ToIntFunction<Integer> original) {
		int step = randompatches$step(), min = randompatches$minFramerate(0), max = randompatches$maxFramerate(0);
		return framerate -> framerate >= 260 ? max : Math.max(min, Math.min(max, framerate / step));
	}

	@Unique
	private static int randompatches$step() {
		return RandomPatches.config().client.framerateLimitSliderStepSize;
	}
}
