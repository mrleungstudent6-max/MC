package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;

@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin {
	@ModifyArg(method = "disconnectFromWorld", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V"))
	private static Screen randompatches$mainMenu(Screen screen) {
		return RandomPatches.config().client.returnToMainMenuAfterDisconnect && !(screen instanceof TitleScreen) ? new TitleScreen() : screen;
	}
}
