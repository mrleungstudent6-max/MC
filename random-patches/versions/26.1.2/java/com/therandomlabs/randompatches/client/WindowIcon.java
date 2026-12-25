package com.therandomlabs.randompatches.client;

import com.mojang.blaze3d.platform.IconSet;
import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.config.RPConfig;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.IoSupplier;

/** Custom window icons, PNG files relative to the game directory. */
public final class WindowIcon {
	private WindowIcon() {}

	/** Null if the normal icon has to be used. */
	public static List<IoSupplier<InputStream>> custom() {
		RPConfig.Window config = RandomPatches.config().window;
		if (!config.customIcon) return null;
		List<IoSupplier<InputStream>> icons = new ArrayList<>();
		for (String name : new String[] {config.icon16, config.icon32, config.icon256}) {
			if (name.isBlank()) continue;
			try {
				Path file = Minecraft.getInstance().gameDirectory.toPath().resolve(name.trim().replace('\\', '/'));
				if (Files.isRegularFile(file)) icons.add(IoSupplier.create(file));
				else RandomPatches.logger.warn("Window icon {} does not exist", file);
			} catch (RuntimeException e) {
				RandomPatches.logger.warn("Invalid path of a window icon: {}", name);
			}
		}
		return icons.isEmpty() ? null : icons;
	}

	public static void update() {
		Minecraft minecraft = Minecraft.getInstance();
		try {
			minecraft.getWindow().setIcon(minecraft.getVanillaPackResources(), SharedConstants.getCurrentVersion().stable() ? IconSet.RELEASE : IconSet.SNAPSHOT);
		} catch (IOException e) {
			RandomPatches.logger.error("Could not set the window icon", e);
		}
	}
}
