package com.therandomlabs.randompatches.mixin.client.keybindings;

import com.therandomlabs.randompatches.client.KeyBindingHandler;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin {
	@Inject(method = "isDown", at = @At("RETURN"), cancellable = true)
	private void randompatches$secondarySprint(CallbackInfoReturnable<Boolean> info) {
		if (!info.getReturnValue() && KeyBindingHandler.isSprintDownThroughSecondary((KeyMapping) (Object) this)) info.setReturnValue(true);
	}

	@Inject(method = "same", at = @At("HEAD"), cancellable = true)
	private void randompatches$noConflict(KeyMapping other, CallbackInfoReturnable<Boolean> info) {
		if (KeyBindingHandler.mayShareKey((KeyMapping) (Object) this, other)) info.setReturnValue(false);
	}
}
