package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.client.ClientHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	@Inject(method = "createTitle", at = @At("HEAD"), cancellable = true)
	private void randompatches$title(CallbackInfoReturnable<String> info) {
		if (RandomPatches.config().window.customTitle) info.setReturnValue(ClientHandler.windowTitle((Minecraft) (Object) this));
	}

	@Inject(method = "<init>", at = @At("TAIL"))
	private void randompatches$init(CallbackInfo info) {
		ClientHandler.init();
	}

	@ModifyArg(method = "disconnectFromWorld", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V"))
	private Screen randompatches$screenAfterDisconnect(Screen screen) {
		return RandomPatches.config().client.returnToMainMenuAfterDisconnect && !(screen instanceof TitleScreen) ? new TitleScreen() : screen;
	}
}
