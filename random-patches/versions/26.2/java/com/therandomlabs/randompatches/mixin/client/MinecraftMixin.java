package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.client.WindowHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	@Inject(method = "createTitle", at = @At("HEAD"), cancellable = true)
	private void randompatches$title(CallbackInfoReturnable<String> info) {
		if (!RandomPatches.config().window.customTitle) return;
		String title = WindowHandler.title();
		if (title != null) info.setReturnValue(title);
	}

	@Inject(method = "onGameLoadFinished", at = @At("TAIL"))
	private void randompatches$loaded(CallbackInfo info) {
		WindowHandler.apply();
	}

	@Inject(method = "disconnectFromWorld", at = @At("TAIL"))
	private void randompatches$mainMenu(Component message, CallbackInfo info) {
		Minecraft minecraft = (Minecraft) (Object) this;
		if (RandomPatches.config().client.returnToMainMenuAfterDisconnect && !(minecraft.gui.screen() instanceof TitleScreen)) minecraft.gui.setScreen(new TitleScreen());
	}
}
