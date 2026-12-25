package com.therandomlabs.randompatches.client;

import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.config.RPConfig;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;

import net.minecraft.server.packs.VanillaPackResources;

/** Icons from the config; like the original mod, a missing size is replaced by another one. */
public final class WindowIcon {
	private WindowIcon() {}

	public static InputStream open(int size, InputStream vanilla) {
		RPConfig.Window config = RandomPatches.config().window;
		if (!config.customIcon) return vanilla;
		String[] paths = size == 16 ? new String[] {config.icon16, config.icon256, config.icon32} : new String[] {config.icon32, config.icon256, config.icon16};
		for (String path : paths) {
			if (path.isEmpty()) continue;
			try {
				InputStream stream = new FileInputStream(path);
				if (vanilla != null) vanilla.close();
				return stream;
			} catch (IOException e) {
				RandomPatches.logger.error("Could not open the window icon {}", path, e);
				return vanilla;
			}
		}
		return vanilla;
	}

	/** After a change of the config. */
	public static void update() {
		if (Minecraft.ON_OSX) return;
		Minecraft minecraft = Minecraft.getInstance();
		VanillaPackResources pack = minecraft.getClientPackSource().getVanillaPack();
		try {
			minecraft.getWindow().setIcon(pack.getResource(PackType.CLIENT_RESOURCES, Identifier.tryParse("icons/icon_16x16.png")),
					pack.getResource(PackType.CLIENT_RESOURCES, Identifier.tryParse("icons/icon_32x32.png")));
		} catch (IOException | RuntimeException e) {
			RandomPatches.logger.error("Could not set the window icon", e);
		}
	}
}
