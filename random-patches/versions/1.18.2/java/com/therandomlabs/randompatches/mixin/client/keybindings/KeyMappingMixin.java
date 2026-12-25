package com.therandomlabs.randompatches.mixin.client.keybindings;

import com.mojang.blaze3d.platform.InputConstants;
import com.therandomlabs.randompatches.client.ExtraKeys;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin {
	/** Minecraft only presses one of the mappings of a key, but the new ones share theirs with "forward" and "sneak". */
	@Inject(method = "set", at = @At("HEAD"), cancellable = true)
	private static void randompatches$setAll(InputConstants.Key key, boolean down, CallbackInfo info) {
		if (ExtraKeys.set(key, down)) info.cancel();
	}

	@Inject(method = "same", at = @At("HEAD"), cancellable = true)
	private void randompatches$noConflict(KeyMapping other, CallbackInfoReturnable<Boolean> info) {
		if (ExtraKeys.mayShareKey((KeyMapping) (Object) this, other)) info.setReturnValue(false);
	}
}
