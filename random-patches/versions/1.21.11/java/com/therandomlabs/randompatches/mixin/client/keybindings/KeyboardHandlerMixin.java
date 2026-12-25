package com.therandomlabs.randompatches.mixin.client.keybindings;

import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.client.KeyBindingHandler;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
	private void randompatches$keyPress(long window, int action, KeyEvent event, CallbackInfo info) {
		if (window == minecraft.getWindow().handle() && action == 1 && KeyBindingHandler.pressed(minecraft, event)) info.cancel();
	}

	/** Ctrl + B stays the narrator key until another one is set. */
	@ModifyConstant(method = "keyPress", constant = @Constant(intValue = 66))
	private int randompatches$narratorKey(int key) {
		return RandomPatches.config().keyBindings.toggleNarrator && !KeyBindingHandler.NARRATOR.isUnbound() ? Integer.MIN_VALUE : key;
	}

	@Redirect(method = "keyPress", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/input/KeyEvent;isEscape()Z"))
	private boolean randompatches$pauseKey(KeyEvent event) {
		return RandomPatches.config().keyBindings.pause ? KeyBindingHandler.PAUSE.matches(event) : event.isEscape();
	}
}
