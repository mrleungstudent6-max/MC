package com.therandomlabs.randompatches.mixin.client.keybindings;

import com.therandomlabs.randompatches.client.RPKeyBindings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
	@Shadow @Final private Minecraft minecraft;

	@Inject(method = "onPress", at = @At("TAIL"))
	private void randompatches$mousePressed(long window, int button, int action, int modifiers, CallbackInfo info) {
		if (window == minecraft.getWindow().getWindow() && minecraft.getOverlay() == null) RPKeyBindings.mousePressed(button, action);
	}
}
