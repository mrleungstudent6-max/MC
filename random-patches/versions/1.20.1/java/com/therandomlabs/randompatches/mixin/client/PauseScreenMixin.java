package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin {
	@ModifyArg(method = "onDisconnect", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/Minecraft;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V"))
	private Screen randompatches$returnToMainMenu(Screen screen) {
		return RandomPatches.config().client.returnToMainMenuAfterDisconnect && !(screen instanceof TitleScreen) ? new TitleScreen() : screen;
	}
}
