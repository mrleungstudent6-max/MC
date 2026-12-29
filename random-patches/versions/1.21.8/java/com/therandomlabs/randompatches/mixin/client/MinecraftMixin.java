package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import com.therandomlabs.randompatches.client.ClientHandler;
import net.minecraft.client.Minecraft;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	@Inject(method = "<init>", at = @At("TAIL"))
	private void randompatches$init(CallbackInfo info) {
		ClientHandler.onGameStarted();
	}

	@Inject(method = "createTitle", at = @At("HEAD"), cancellable = true)
	private void randompatches$title(CallbackInfoReturnable<String> info) {
		if (RandomPatches.config().window.customTitle) info.setReturnValue(ClientHandler.windowTitle());
	}
}
