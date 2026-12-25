package com.therandomlabs.randompatches.client;

import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.config.RPConfig;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.IoSupplier;

public final class WindowIcon {
	/** Implemented by the window. */
	public interface Target {
		void randompatches$setIcon(List<IoSupplier<InputStream>> icons);
	}

	private WindowIcon() {}

	/** The images from the config, empty for the vanilla icon. Paths are relative to the game folder. */
	public static List<IoSupplier<InputStream>> icons() {
		RPConfig.Window config = RandomPatches.config().window;
		List<IoSupplier<InputStream>> icons = new ArrayList<>();
		if (!config.customIcon) return icons;
		Set<String> paths = new LinkedHashSet<>(List.of(config.icon16, config.icon32, config.icon256));
		for (String name : paths) {
			if (name.isBlank()) continue;
			try {
				Path path = Minecraft.getInstance().gameDirectory.toPath().resolve(name.replace('\\', '/'));
				if (Files.isRegularFile(path)) icons.add(() -> Files.newInputStream(path));
				else RandomPatches.logger.error("The window icon {} does not exist", path);
			} catch (InvalidPathException e) {
				RandomPatches.logger.error("Invalid path of a window icon: {}", name);
			}
		}
		return icons;
	}

	public static void apply() {
		List<IoSupplier<InputStream>> icons = icons();
		if (icons.isEmpty()) return;
		try {
			((Target) (Object) Minecraft.getInstance().getWindow()).randompatches$setIcon(icons);
		} catch (Exception e) {
			RandomPatches.logger.error("Could not set the window icon", e);
		}
	}
}
