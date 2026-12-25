package com.therandomlabs.randompatches.mixin.client.keybindings;

import com.mojang.blaze3d.platform.InputConstants;
import com.therandomlabs.randompatches.client.RPKeyBindings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
	@Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
	private void randompatches$mouseKeys(long window, MouseButtonInfo button, int action, CallbackInfo info) {
		if (action == 1 && window == Minecraft.getInstance().getWindow().handle()
				&& RPKeyBindings.mousePressed(InputConstants.Type.MOUSE.getOrCreate(button.button()))) info.cancel();
	}
}
