package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.client.ContributorCapes;
import com.therandomlabs.randompatches.client.RPKeys;
import com.therandomlabs.randompatches.client.WindowTitle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.main.GameConfig;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	@Inject(method = "<init>", at = @At("TAIL"))
	private void randompatches$started(GameConfig config, CallbackInfo info) {
		ContributorCapes.download();
	}

	@Inject(method = "createTitle", at = @At("HEAD"), cancellable = true)
	private void randompatches$title(CallbackInfoReturnable<String> info) {
		if (!RandomPatches.config().window.customTitle) return;
		Minecraft minecraft = (Minecraft) (Object) this;
		ClientPacketListener connection = minecraft.getConnection();
		String activity = null;
		if (connection != null && connection.getConnection().isConnected()) {
			ServerData server = minecraft.getCurrentServer();
			boolean local = minecraft.getSingleplayerServer() != null;
			if (local && !minecraft.getSingleplayerServer().isPublished()) activity = "singleplayer";
			else if (server != null && server.isRealm()) activity = "multiplayer.realms";
			else if (!local && (server == null || !server.isLan())) activity = "multiplayer.other";
			else activity = "multiplayer.lan";
			activity = I18n.get("title." + activity);
		}
		info.setReturnValue(WindowTitle.get(activity));
	}

	@Inject(method = "disconnectFromWorld", at = @At("TAIL"))
	private void randompatches$toMainMenu(Component message, CallbackInfo info) {
		Minecraft minecraft = (Minecraft) (Object) this;
		if (RandomPatches.config().client.returnToMainMenuAfterDisconnect && !(minecraft.gui.screen() instanceof TitleScreen)) {
			minecraft.gui.setScreen(new TitleScreen());
		}
	}

	@Inject(method = "handleKeybinds", at = @At("HEAD"))
	private void randompatches$keys(CallbackInfo info) {
		RPKeys.handleClicks((Minecraft) (Object) this);
	}
}
