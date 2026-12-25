package com.therandomlabs.randompatches.mixin.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.client.RPKeys;
import net.minecraft.client.KeyboardHandler;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
	private static final int RANDOMPATCHES$NEVER = Integer.MIN_VALUE; // -1 is used for unknown keys
	private static final String RANDOMPATCHES$GET_KEY = "Lcom/mojang/blaze3d/platform/InputConstants;getKey(II)Lcom/mojang/blaze3d/platform/InputConstants$Key;";
	@Shadow private boolean handledDebugKey;

	@ModifyConstant(method = "keyPress", constant = @Constant(intValue = GLFW.GLFW_KEY_B))
	private int randompatches$narrator(int key) {
		return RPKeys.narrator != null && !RPKeys.narrator.isUnbound() ? RANDOMPATCHES$NEVER : key;
	}

	@ModifyConstant(method = "keyPress", constant = @Constant(intValue = GLFW.GLFW_KEY_ESCAPE))
	private int randompatches$pause(int key) {
		return RPKeys.pause != null ? RANDOMPATCHES$NEVER : key;
	}

	@ModifyConstant(method = "keyPress", constant = @Constant(intValue = GLFW.GLFW_KEY_F1))
	private int randompatches$gui(int key) {
		return RPKeys.gui != null ? RANDOMPATCHES$NEVER : key;
	}

	@ModifyConstant(method = "keyPress", constant = @Constant(intValue = GLFW.GLFW_KEY_F3, ordinal = 0),
			slice = @Slice(from = @At(value = "INVOKE", target = RANDOMPATCHES$GET_KEY)))
	private int randompatches$debugInfo(int key) {
		return RPKeys.debugInfo != null ? RANDOMPATCHES$NEVER : key;
	}

	@Inject(method = "keyPress", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;getNarrator()Lnet/minecraft/client/GameNarrator;"), cancellable = true)
	private void randompatches$beforeScreen(long window, int key, int scanCode, int action, int modifiers, CallbackInfo info) {
		if (action == GLFW.GLFW_PRESS && RPKeys.beforeScreen(InputConstants.getKey(key, scanCode))) info.cancel();
	}

	@Inject(method = "keyPress", at = @At(value = "INVOKE", target = RANDOMPATCHES$GET_KEY))
	private void randompatches$inGame(long window, int key, int scanCode, int action, int modifiers, CallbackInfo info) {
		InputConstants.Key input = InputConstants.getKey(key, scanCode);
		if (action != GLFW.GLFW_RELEASE) {
			RPKeys.pressed(input);
			return;
		}
		RPKeys.released(input, handledDebugKey);
		if (key == GLFW.GLFW_KEY_F3 && RPKeys.debugInfo != null) handledDebugKey = false;
	}
}
