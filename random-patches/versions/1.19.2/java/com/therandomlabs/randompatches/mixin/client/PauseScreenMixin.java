package com.therandomlabs.randompatches.mixin.client;

import com.mojang.realmsclient.RealmsMainScreen;
import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin {
	/** Used in the lambda of the disconnect button, whose name depends on the loader. */
	@ModifyArg(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V"))
	private Screen randompatches$mainMenu(Screen screen) {
		return (screen instanceof JoinMultiplayerScreen || screen instanceof RealmsMainScreen) && RandomPatches.config().client.returnToMainMenuAfterDisconnect
				? new TitleScreen() : screen;
	}
}
