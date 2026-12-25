package com.therandomlabs.randompatches.mixin.client.keybindings;

import com.mojang.blaze3d.platform.InputConstants;
import com.therandomlabs.randompatches.client.RPKeyMappings;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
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
	@Shadow @Final private Minecraft minecraft;

	@Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
	private void randompatches$keys(long handle, int action, KeyEvent event, CallbackInfo info) {
		if (handle != minecraft.getWindow().handle() || action == InputConstants.RELEASE) return;
		Screen screen = minecraft.gui.screen();
		if (screen instanceof KeyBindsScreen || screen != null && screen.getFocused() instanceof EditBox box && box.canConsumeInput()) return;
		if (RPKeyMappings.NARRATOR != null && RPKeyMappings.NARRATOR.matches(event) && !RPKeyMappings.NARRATOR.isUnbound()) RPKeyMappings.toggleNarrator();
		if (action == InputConstants.PRESS && !event.isEscape() && RPKeyMappings.PAUSE != null && RPKeyMappings.PAUSE.matches(event)
				&& RPKeyMappings.closePauseMenu()) info.cancel();
	}

	/** B, for Ctrl + B */
	@ModifyConstant(method = "keyPress", constant = @Constant(intValue = 66))
	private int randompatches$narratorKey(int key) {
		return RPKeyMappings.NARRATOR == null || RPKeyMappings.NARRATOR.isUnbound() ? key : Integer.MIN_VALUE;
	}

	/** Only reached without a screen; to close screens, Escape always works. */
	@Redirect(method = "keyPress", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/input/KeyEvent;isEscape()Z"))
	private boolean randompatches$pauseKey(KeyEvent event) {
		return RPKeyMappings.PAUSE == null ? event.isEscape() : RPKeyMappings.PAUSE.matches(event);
	}
}
