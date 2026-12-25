package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;

/** The framerate limit is IntRange(1, 26) with values of position * 10. */
@Mixin(Options.class)
public abstract class OptionMixin {
	private static final String RANGE = "Lnet/minecraft/client/OptionInstance$IntRange;<init>(II)V";
	private static final String XMAP = "Lnet/minecraft/client/OptionInstance$IntRange;xmap(Ljava/util/function/IntFunction;Ljava/util/function/ToIntFunction;)Lnet/minecraft/client/OptionInstance$SliderableValueSet;";

	private static int step() {
		return RandomPatches.config().client.framerateLimitSliderStepSize;
	}

	private static int last() {
		return (259 + step()) / step(); // rounded up, 260 = unlimited has to be reachable
	}

	@ModifyArg(method = "<init>", index = 0, at = @At(value = "INVOKE", target = RANGE, ordinal = 0),
			slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=options.framerateLimit")))
	private int randompatches$first(int position) {
		return (9 + step()) / step();
	}

	@ModifyArg(method = "<init>", index = 1, at = @At(value = "INVOKE", target = RANGE, ordinal = 0),
			slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=options.framerateLimit")))
	private int randompatches$last(int position) {
		return last();
	}

	@ModifyArg(method = "<init>", index = 0, at = @At(value = "INVOKE", target = XMAP, ordinal = 0),
			slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=options.framerateLimit")))
	private IntFunction<Integer> randompatches$toFramerate(IntFunction<Integer> original) {
		return position -> Math.min(position * step(), 260);
	}

	@ModifyArg(method = "<init>", index = 1, at = @At(value = "INVOKE", target = XMAP, ordinal = 0),
			slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=options.framerateLimit")))
	private ToIntFunction<Integer> randompatches$toPosition(ToIntFunction<Integer> original) {
		return framerate -> framerate >= 260 ? last() : framerate / step();
	}
}
