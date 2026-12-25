package com.therandomlabs.randompatches.mixin.client;

import com.mojang.serialization.Lifecycle;
import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.client.WindowTitle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.level.storage.WorldData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	@Inject(method = "createTitle", at = @At("HEAD"), cancellable = true)
	private void randompatches$title(CallbackInfoReturnable<String> info) {
		if (!RandomPatches.config().window.customTitle) return;
		try {
			info.setReturnValue(WindowTitle.get(randompatches$activity()));
		} catch (NullPointerException e) {
			// The very first title may be set before the mod loader knows its mods; it is set again later
		}
	}

	@Unique
	private static String randompatches$activity() {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.getConnection() == null || !minecraft.getConnection().getConnection().isConnected()) return null;
		if (minecraft.getSingleplayerServer() != null && !minecraft.getSingleplayerServer().isPublished()) return I18n.get("title.singleplayer");
		if (minecraft.isConnectedToRealms()) return I18n.get("title.multiplayer.realms");
		boolean other = minecraft.getSingleplayerServer() == null && (minecraft.getCurrentServer() == null || !minecraft.getCurrentServer().isLan());
		return I18n.get(other ? "title.multiplayer.other" : "title.multiplayer.lan");
	}

	@Redirect(method = "doLoadLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/WorldData;worldGenSettingsLifecycle()Lcom/mojang/serialization/Lifecycle;"))
	private Lifecycle randompatches$noExperimentalWarning(WorldData data) {
		return RandomPatches.config().client.disableExperimentalSettingsWarning ? Lifecycle.stable() : data.worldGenSettingsLifecycle();
	}
}
