package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.client.WindowIcon;
import com.therandomlabs.randompatches.client.WindowTitle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.server.IntegratedServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	@Shadow private IntegratedServer singleplayerServer;

	@Shadow public abstract ClientPacketListener getConnection();

	@Shadow public abstract boolean isConnectedToRealms();

	@Shadow public abstract ServerData getCurrentServer();

	@Inject(method = "createTitle", at = @At("HEAD"), cancellable = true)
	private void randompatches$windowTitle(CallbackInfoReturnable<String> info) {
		if (!RandomPatches.config().window.customTitle) return;
		String activity = null;
		ClientPacketListener listener = getConnection();
		if (listener != null && listener.getConnection().isConnected()) {
			if (singleplayerServer != null && !singleplayerServer.isPublished()) activity = I18n.get("title.singleplayer");
			else if (isConnectedToRealms()) activity = I18n.get("title.multiplayer.realms");
			else if (singleplayerServer == null && (getCurrentServer() == null || !getCurrentServer().isLan())) activity = I18n.get("title.multiplayer.other");
			else activity = I18n.get("title.multiplayer.lan");
		}
		info.setReturnValue(WindowTitle.get(activity));
	}

	@Inject(method = "<init>", at = @At("TAIL"))
	private void randompatches$windowIcon(CallbackInfo info) {
		WindowIcon.apply();
	}
}
