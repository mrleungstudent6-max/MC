package com.therandomlabs.randompatches.mixin.client.keybindings;

import com.therandomlabs.randompatches.client.KeyBindingHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
	private void randompatches$onButton(long window, MouseButtonInfo button, int action, CallbackInfo info) {
		if (window == minecraft.getWindow().handle() && action == 1 && minecraft.getOverlay() == null
				&& KeyBindingHandler.pressed(minecraft, new MouseButtonEvent(0, 0, button))) info.cancel();
	}
}
