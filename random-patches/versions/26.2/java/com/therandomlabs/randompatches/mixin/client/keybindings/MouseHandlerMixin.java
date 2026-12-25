package com.therandomlabs.randompatches.mixin.client.keybindings;

import com.mojang.blaze3d.platform.InputConstants;
import com.therandomlabs.randompatches.client.RPKeyMappings;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The narrator and pause keys can be mouse buttons too. */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
	@Shadow @Final private Minecraft minecraft;

	@Inject(method = "onButton", at = @At("TAIL"))
	private void randompatches$buttons(long handle, MouseButtonInfo button, int action, CallbackInfo info) {
		if (handle != minecraft.getWindow().handle() || action != InputConstants.PRESS || minecraft.gui.overlay() != null || minecraft.gui.screen() != null) return;
		if (randompatches$is(RPKeyMappings.NARRATOR, button)) RPKeyMappings.toggleNarrator();
		if (randompatches$is(RPKeyMappings.PAUSE, button)) minecraft.pauseGame(false);
	}

	private static boolean randompatches$is(KeyMapping mapping, MouseButtonInfo button) {
		return mapping != null && mapping.saveString().equals(InputConstants.Type.MOUSE.getOrCreate(button.button()).getName());
	}
}
