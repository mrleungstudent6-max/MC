package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.client.WindowTitle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.server.IntegratedServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	@Shadow
	private IntegratedServer singleplayerServer;

	@Shadow
	public abstract ClientPacketListener getConnection();

	@Shadow
	public abstract ServerData getCurrentServer();

	@Inject(method = "createTitle", at = @At("HEAD"), cancellable = true)
	private void randompatches$title(CallbackInfoReturnable<String> info) {
		if (!RandomPatches.config().window.customTitle) return;
		String activity = null;
		ClientPacketListener connection = getConnection();
		if (connection != null && connection.getConnection().isConnected()) {
			ServerData server = getCurrentServer();
			if (singleplayerServer != null && !singleplayerServer.isPublished()) activity = "title.singleplayer";
			else if (server != null && server.isRealm()) activity = "title.multiplayer.realms";
			else if (singleplayerServer == null && (server == null || !server.isLan())) activity = "title.multiplayer.other";
			else activity = "title.multiplayer.lan";
			activity = I18n.get(activity);
		}
		info.setReturnValue(WindowTitle.get(activity));
	}

	@ModifyArg(method = "disconnectFromWorld", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V"))
	private Screen randompatches$mainMenu(Screen screen) {
		return RandomPatches.config().client.returnToMainMenuAfterDisconnect && !(screen instanceof TitleScreen) ? new TitleScreen() : screen;
	}
}
