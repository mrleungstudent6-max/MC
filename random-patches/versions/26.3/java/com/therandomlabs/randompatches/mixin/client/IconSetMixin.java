package com.therandomlabs.randompatches.mixin.client;

import com.mojang.blaze3d.platform.IconSet;
import com.therandomlabs.randompatches.RandomPatches;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.IoSupplier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(IconSet.class)
public abstract class IconSetMixin {
	@Inject(method = "getStandardIcons", at = @At("HEAD"), cancellable = true)
	private void randompatches$icons(CallbackInfoReturnable<List<IoSupplier<InputStream>>> info) {
		if (!RandomPatches.config().window.customIcon) return;
		Set<String> paths = new LinkedHashSet<>(Arrays.asList(
				RandomPatches.config().window.icon256, RandomPatches.config().window.icon32, RandomPatches.config().window.icon16));
		List<IoSupplier<InputStream>> icons = new ArrayList<>();
		for (String path : paths) {
			if (path.trim().isEmpty()) continue;
			try {
				Path file = Minecraft.getInstance().gameDirectory.toPath().resolve(path.trim().replace('\\', '/'));
				if (Files.isRegularFile(file)) icons.add(IoSupplier.create(file));
				else RandomPatches.logger.error("The window icon {} does not exist", file);
			} catch (java.nio.file.InvalidPathException e) {
				RandomPatches.logger.error("The path of the window icon is not valid", e);
			}
		}
		if (!icons.isEmpty()) info.setReturnValue(icons);
	}
}
