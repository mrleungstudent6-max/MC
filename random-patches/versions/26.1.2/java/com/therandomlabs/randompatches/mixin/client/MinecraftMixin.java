package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.client.WindowTitle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	@Inject(method = "createTitle", at = @At("HEAD"), cancellable = true)
	private void randompatches$title(CallbackInfoReturnable<String> info) {
		if (RandomPatches.config().window.customTitle) info.setReturnValue(WindowTitle.get(randompatches$activity()));
	}

	@Unique
	private static String randompatches$activity() {
		Minecraft minecraft = Minecraft.getInstance();
		ClientPacketListener connection = minecraft.getConnection();
		if (connection == null || !connection.getConnection().isConnected()) return null;
		ServerData server = minecraft.getCurrentServer();
		if (minecraft.getSingleplayerServer() != null) return I18n.get(minecraft.getSingleplayerServer().isPublished() ? "title.multiplayer.lan" : "title.singleplayer");
		if (server != null && server.isRealm()) return I18n.get("title.multiplayer.realms");
		return I18n.get(server != null && server.isLan() ? "title.multiplayer.lan" : "title.multiplayer.other");
	}

	@Inject(method = "disconnectFromWorld", at = @At("TAIL"))
	private void randompatches$mainMenu(Component message, CallbackInfo info) {
		if (RandomPatches.config().client.returnToMainMenuAfterDisconnect) Minecraft.getInstance().setScreen(new TitleScreen());
	}
}
