package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.client.KeyBindings;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
	@Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
	private void randompatches$keyPressed(long window, int action, KeyEvent event, CallbackInfo info) {
		Minecraft minecraft = Minecraft.getInstance();
		if (window == minecraft.getWindow().handle() && action == 1 && !(minecraft.screen instanceof KeyBindsScreen) && KeyBindings.keyPressed(event)) info.cancel();
	}

	@Redirect(method = "keyPress", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/input/KeyEvent;isEscape()Z"))
	private boolean randompatches$pause(KeyEvent event) {
		return KeyBindings.isPause(event);
	}

	/** Key B */
	@ModifyConstant(method = "keyPress", constant = @Constant(intValue = 66))
	private int randompatches$narratorHotkey(int key) {
		return KeyBindings.replacesNarratorHotkey() ? Integer.MIN_VALUE : key;
	}
}
