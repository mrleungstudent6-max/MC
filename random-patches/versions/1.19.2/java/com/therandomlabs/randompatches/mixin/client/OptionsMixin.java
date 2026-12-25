package com.therandomlabs.randompatches.mixin.client;

import com.mojang.serialization.Codec;
import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.client.RPKeys;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Options.class)
public abstract class OptionsMixin {
	private boolean randompatches$prepared;
	@Shadow @Final @Mutable public KeyMapping[] keyMappings;
	@Shadow @Final @Mutable private OptionInstance<Integer> framerateLimit;

	/** Called by the constructor, before the saved values are read. */
	@Inject(method = "load()V", at = @At("HEAD"))
	private void randompatches$prepare(CallbackInfo info) {
		if (randompatches$prepared) return;
		randompatches$prepared = true;
		keyMappings = RPKeys.register(keyMappings);

		int step = RandomPatches.config().client.framerateLimitSliderStepSize;
		if (step == 10) return;
		int steps = (250 + step - 1) / step;
		framerateLimit = new OptionInstance<>("options.framerateLimit", OptionInstance.noTooltip(),
				(name, value) -> Options.genericValueLabel(name, value == 260
						? Component.translatable("options.framerateLimit.max") : Component.translatable("options.framerate", value)),
				new OptionInstance.IntRange(0, steps).xmap(i -> Math.min(10 + i * step, 260), value -> (value - 10 + step - 1) / step),
				Codec.intRange(10, 260), 120, value -> Minecraft.getInstance().getWindow().setFramerateLimit(value));
	}
}
