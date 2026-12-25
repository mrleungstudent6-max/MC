package com.therandomlabs.randompatches.mixin.client.keybindings;

import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.client.RPKeyBindings;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
	@Redirect(method = "keyPress", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/input/KeyEvent;isEscape()Z"))
	private boolean randompatches$pause(KeyEvent event) {
		return RandomPatches.config().keyBindings.pause ? RPKeyBindings.PAUSE.matches(event) : event.isEscape();
	}

	/** The second call belongs to the narrator hotkey; the check for text fields was done before. */
	@Redirect(method = "keyPress", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/input/KeyEvent;hasControlDownWithQuirk()Z", ordinal = 1))
	private boolean randompatches$narrator(KeyEvent event) {
		if (!RandomPatches.config().keyBindings.toggleNarrator || RPKeyBindings.TOGGLE_NARRATOR.isUnbound()) return event.hasControlDownWithQuirk();
		if (RPKeyBindings.TOGGLE_NARRATOR.matches(event)) RPKeyBindings.toggleNarrator();
		return false;
	}

	@Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
	private void randompatches$unpause(long window, int action, KeyEvent event, CallbackInfo info) {
		// Escape closes the screen already
		if (action == 1 && !event.isEscape() && RPKeyBindings.PAUSE.matches(event) && RPKeyBindings.unpause()) info.cancel();
	}
}
