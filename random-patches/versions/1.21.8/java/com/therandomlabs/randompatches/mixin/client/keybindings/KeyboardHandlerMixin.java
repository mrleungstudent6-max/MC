package com.therandomlabs.randompatches.mixin.client.keybindings;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import com.therandomlabs.randompatches.client.KeyBindingHandler;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Shadow
	private boolean handledDebugKey;

	@Inject(method = "keyPress", at = @At("HEAD"))
	private void randompatches$narrator(long window, int key, int scanCode, int action, int modifiers, CallbackInfo info) {
		if (window == minecraft.getWindow().getWindow()) KeyBindingHandler.onNarratorKey(key, scanCode, action);
	}

	/** Only reached if the screen did not use the key. */
	@Inject(method = "keyPress", at = @At(value = "INVOKE",
			target = "Lcom/mojang/blaze3d/platform/InputConstants;getKey(II)Lcom/mojang/blaze3d/platform/InputConstants$Key;"))
	private void randompatches$keys(long window, int key, int scanCode, int action, int modifiers, CallbackInfo info) {
		boolean usedWithF3 = key == GLFW.GLFW_KEY_F3 && handledDebugKey;
		KeyBindingHandler.onKey(key, scanCode, action, usedWithF3);
		if (KeyBindingHandler.DEBUG_INFO != null && key == GLFW.GLFW_KEY_F3 && action == GLFW.GLFW_RELEASE) handledDebugKey = false;
	}

	// Integer.MIN_VALUE is never sent as a key

	@ModifyConstant(method = "keyPress", constant = @Constant(intValue = GLFW.GLFW_KEY_B))
	private int randompatches$vanillaNarrator(int key) {
		return KeyBindingHandler.NARRATOR == null ? key : Integer.MIN_VALUE;
	}

	@ModifyConstant(method = "keyPress", constant = @Constant(intValue = GLFW.GLFW_KEY_ESCAPE))
	private int randompatches$vanillaPause(int key) {
		return KeyBindingHandler.PAUSE == null ? key : Integer.MIN_VALUE;
	}

	@ModifyConstant(method = "keyPress", constant = @Constant(intValue = GLFW.GLFW_KEY_F1))
	private int randompatches$vanillaGui(int key) {
		return KeyBindingHandler.GUI == null ? key : Integer.MIN_VALUE;
	}

	@ModifyConstant(method = "keyPress", constant = @Constant(intValue = GLFW.GLFW_KEY_F3, ordinal = 0), slice = @Slice(from = @At(value = "INVOKE",
			target = "Lcom/mojang/blaze3d/platform/InputConstants;getKey(II)Lcom/mojang/blaze3d/platform/InputConstants$Key;")))
	private int randompatches$vanillaDebugInfo(int key) {
		return KeyBindingHandler.DEBUG_INFO == null ? key : Integer.MIN_VALUE;
	}
}
