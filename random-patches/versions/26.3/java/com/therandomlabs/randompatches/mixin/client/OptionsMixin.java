package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.client.RPKeyBindings;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Options.class)
public abstract class OptionsMixin {
	@Shadow
	@Final
	@Mutable
	public KeyMapping[] keyMappings;

	@Shadow
	@Final
	private OptionInstance<Integer> framerateLimit;

	@Inject(method = "load()V", at = @At("HEAD"))
	private void randompatches$beforeLoad(CallbackInfo info) {
		keyMappings = RPKeyBindings.addTo(keyMappings);
		int step = RandomPatches.config().client.framerateLimitSliderStepSize;
		if (step == 10) return; // vanilla
		// 10 to 260 (= unlimited) in steps
		((OptionInstanceAccessor) (Object) framerateLimit).randompatches$setValues(new OptionInstance.IntRange((9 + step) / step, (259 + step) / step)
				.xmap(value -> Math.min(260, value * step), value -> (value + step - 1) / step, true));
	}
}
