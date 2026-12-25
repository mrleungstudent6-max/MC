package com.therandomlabs.randompatches.mixin.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.therandomlabs.randompatches.client.RPKeys;
import net.minecraft.client.MouseHandler;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
	@Inject(method = "onPress", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;set(Lcom/mojang/blaze3d/platform/InputConstants$Key;Z)V"))
	private void randompatches$inGame(long window, int button, int action, int modifiers, CallbackInfo info) {
		InputConstants.Key input = InputConstants.Type.MOUSE.getOrCreate(button);
		if (action == GLFW.GLFW_RELEASE) {
			RPKeys.released(input, false);
		} else {
			RPKeys.beforeScreen(input);
			RPKeys.pressed(input);
		}
	}
}
