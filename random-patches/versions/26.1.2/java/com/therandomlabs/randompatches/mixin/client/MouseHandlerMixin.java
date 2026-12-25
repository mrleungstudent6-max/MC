package com.therandomlabs.randompatches.mixin.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.therandomlabs.randompatches.client.KeyBindings;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
	@ModifyArg(method = "onButton", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;click(Lcom/mojang/blaze3d/platform/InputConstants$Key;)V"))
	private InputConstants.Key randompatches$pressed(InputConstants.Key button) {
		KeyBindings.mousePressed(button);
		return button;
	}
}
