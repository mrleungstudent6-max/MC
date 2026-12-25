package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.client.RPKeys;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
	@Shadow @Final private Minecraft minecraft;

	/** Escape closes the pause screen by itself, another pause key does not. */
	@Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
	private void randompatches$unpause(long window, int action, KeyEvent event, CallbackInfo info) {
		if (action == 1 && RPKeys.PAUSE != null && !event.isEscape() && RPKeys.PAUSE.matches(event)
				&& minecraft.gui.screen() instanceof PauseScreen screen && screen.showsPauseMenu()) {
			screen.onClose();
			info.cancel();
		}
	}

	@Redirect(method = "keyPress", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/input/KeyEvent;isEscape()Z"))
	private boolean randompatches$pause(KeyEvent event) {
		return RPKeys.PAUSE == null ? event.isEscape() : RPKeys.PAUSE.matches(event);
	}
}
