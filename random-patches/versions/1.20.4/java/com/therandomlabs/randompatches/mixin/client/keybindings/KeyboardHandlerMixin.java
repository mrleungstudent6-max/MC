package com.therandomlabs.randompatches.mixin.client.keybindings;

import com.therandomlabs.randompatches.client.DebugKeyState;
import com.therandomlabs.randompatches.client.RPKeyBindings;
import net.minecraft.client.KeyboardHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin implements DebugKeyState {
	private static final int NO_KEY = Integer.MIN_VALUE; // some real keys are -1

	@Shadow private boolean handledDebugKey;

	@Override
	public boolean randompatches$resetHandledDebugKey() {
		boolean handled = handledDebugKey;
		handledDebugKey = false;
		return handled;
	}

	@Inject(method = "keyPress", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;getNarrator()Lnet/minecraft/client/GameNarrator;", ordinal = 0))
	private void randompatches$keyPressed(long window, int key, int scanCode, int action, int modifiers, CallbackInfo info) {
		RPKeyBindings.keyPressed(key, scanCode, action);
	}

	@ModifyConstant(method = "keyPress", constant = @Constant(intValue = 66))
	private int randompatches$narratorKey(int key) {
		return RPKeyBindings.narrator == null ? key : NO_KEY;
	}

	@ModifyConstant(method = "keyPress", constant = @Constant(intValue = 256))
	private int randompatches$pauseKey(int key) {
		return RPKeyBindings.pause == null ? key : NO_KEY;
	}

	@ModifyConstant(method = "keyPress", constant = @Constant(intValue = 290))
	private int randompatches$guiKey(int key) {
		return RPKeyBindings.gui == null ? key : NO_KEY;
	}

	/** Only the first F3 after this call toggles the debug screen, the others are for combinations. */
	@ModifyConstant(method = "keyPress", constant = @Constant(intValue = 292, ordinal = 0),
			slice = @Slice(from = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/InputConstants;getKey(II)Lcom/mojang/blaze3d/platform/InputConstants$Key;")))
	private int randompatches$debugKey(int key) {
		return RPKeyBindings.debugInfo == null ? key : NO_KEY;
	}
}
