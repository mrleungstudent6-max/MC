package com.therandomlabs.randompatches.mixin.client;

import com.mojang.blaze3d.platform.IconSet;
import com.therandomlabs.randompatches.client.ClientHandler;
import java.io.InputStream;
import java.util.List;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.IoSupplier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(IconSet.class)
public abstract class IconSetMixin {
	@Inject(method = "getStandardIcons", at = @At("HEAD"), cancellable = true)
	private void randompatches$icons(PackResources resources, CallbackInfoReturnable<List<IoSupplier<InputStream>>> info) {
		List<IoSupplier<InputStream>> icons = ClientHandler.windowIcons();
		if (!icons.isEmpty()) info.setReturnValue(icons);
	}

	@Inject(method = "getMacIcon", at = @At("HEAD"), cancellable = true)
	private void randompatches$macIcon(PackResources resources, CallbackInfoReturnable<IoSupplier<InputStream>> info) {
		List<IoSupplier<InputStream>> icons = ClientHandler.windowIcons();
		if (!icons.isEmpty()) info.setReturnValue(icons.get(icons.size() - 1));
	}
}
