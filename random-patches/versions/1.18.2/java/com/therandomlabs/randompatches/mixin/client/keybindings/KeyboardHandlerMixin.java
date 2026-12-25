package com.therandomlabs.randompatches.mixin.client.keybindings;

import com.mojang.blaze3d.platform.InputConstants;
import com.therandomlabs.randompatches.client.ExtraKeys;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
	/** Never the code of a real key. */
	@Unique
	private static final int randompatches$NONE = Integer.MIN_VALUE;

	@Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
	private void randompatches$anywhere(long window, int code, int scanCode, int action, int modifiers, CallbackInfo info) {
		Minecraft minecraft = Minecraft.getInstance();
		if (window != minecraft.getWindow().getWindow() || action != 1) return;
		InputConstants.Key key = InputConstants.getKey(code, scanCode);
		ExtraKeys.narrator(key);
		if (code != InputConstants.KEY_ESCAPE && minecraft.screen instanceof PauseScreen && ExtraKeys.PAUSE.matches(key)) {
			minecraft.screen.onClose();
			info.cancel();
		}
	}

	/** Reached unless a screen has used the key. */
	@Inject(method = "keyPress", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/InputConstants;getKey(II)Lcom/mojang/blaze3d/platform/InputConstants$Key;"))
	private void randompatches$inGame(long window, int code, int scanCode, int action, int modifiers, CallbackInfo info) {
		ExtraKeys.inGame(InputConstants.getKey(code, scanCode), action);
	}

	/** Without a key for the new mapping, Ctrl + B still works. */
	@ModifyConstant(method = "keyPress", constant = @Constant(intValue = InputConstants.KEY_B))
	private int randompatches$narratorKey(int key) {
		return ExtraKeys.NARRATOR.active() && !ExtraKeys.NARRATOR.mapping.isUnbound() ? randompatches$NONE : key;
	}

	@ModifyConstant(method = "keyPress", constant = @Constant(intValue = InputConstants.KEY_ESCAPE))
	private int randompatches$pauseKey(int key) {
		return ExtraKeys.PAUSE.active() ? randompatches$NONE : key;
	}

	@ModifyConstant(method = "keyPress", constant = @Constant(intValue = InputConstants.KEY_F1))
	private int randompatches$guiKey(int key) {
		return ExtraKeys.GUI.active() ? randompatches$NONE : key;
	}

	/** Only the release of the key; F3 combinations stay as they are. */
	@ModifyConstant(method = "keyPress", constant = @Constant(intValue = InputConstants.KEY_F3, ordinal = 0), slice = @Slice(from = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/InputConstants;getKey(II)Lcom/mojang/blaze3d/platform/InputConstants$Key;")))
	private int randompatches$debugKey(int key) {
		return ExtraKeys.DEBUG_INFO.active() ? randompatches$NONE : key;
	}
}
