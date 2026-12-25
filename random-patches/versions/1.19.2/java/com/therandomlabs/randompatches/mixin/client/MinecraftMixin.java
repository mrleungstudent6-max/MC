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
	private boolean randompatches$started;
	@Shadow private IntegratedServer singleplayerServer;
	@Shadow private ServerData currentServer;

	@Shadow public abstract ClientPacketListener getConnection();

	@Shadow public abstract boolean isConnectedToRealms();

	@Shadow public abstract void updateTitle();

	@Inject(method = "createTitle", at = @At("HEAD"), cancellable = true)
	private void randompatches$title(CallbackInfoReturnable<String> info) {
		// The window is created before the mods are known
		if (!randompatches$started || !RandomPatches.config().window.customTitle) return;
		ClientPacketListener connection = getConnection();
		String activity = null;
		if (connection != null && connection.getConnection().isConnected()) {
			String key;
			if (singleplayerServer != null && !singleplayerServer.isPublished()) key = "title.singleplayer";
			else if (isConnectedToRealms()) key = "title.multiplayer.realms";
			else if (singleplayerServer == null && (currentServer == null || !currentServer.isLan())) key = "title.multiplayer.other";
			else key = "title.multiplayer.lan";
			activity = I18n.get(key);
		}
		info.setReturnValue(WindowTitle.get(activity));
	}

	@Inject(method = "<init>", at = @At("RETURN"))
	private void randompatches$started(CallbackInfo info) {
		randompatches$started = true;
		updateTitle();
		WindowIcon.update();
	}
}
