package com.therandomlabs.randompatches.mixin.client.keybindings;

import com.mojang.blaze3d.platform.InputConstants;
import com.therandomlabs.randompatches.client.ExtraKeys;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
	/** The new key mappings can be mouse buttons, too. */
	@Inject(method = "onPress", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;set(Lcom/mojang/blaze3d/platform/InputConstants$Key;Z)V"))
	private void randompatches$button(long window, int button, int action, int modifiers, CallbackInfo info) {
		InputConstants.Key key = InputConstants.Type.MOUSE.getOrCreate(button);
		if (action == 1) ExtraKeys.narrator(key);
		ExtraKeys.inGame(key, action);
	}
}
