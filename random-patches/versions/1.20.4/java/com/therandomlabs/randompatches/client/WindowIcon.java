package com.therandomlabs.randompatches.client;

import com.mojang.blaze3d.platform.MacosUtil;
import com.mojang.blaze3d.platform.NativeImage;
import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.config.RPConfig;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.system.MemoryUtil;

/** Replaces the window icon if at least one path is configured. */
public final class WindowIcon {
	private WindowIcon() {}

	public static void apply() {
		RPConfig.Window config = RandomPatches.config().window;
		Set<String> paths = new LinkedHashSet<>();
		for (String path : new String[] {config.icon256, config.icon32, config.icon16}) if (!path.trim().isEmpty()) paths.add(path.trim().replace('\\', '/'));
		if (!config.customIcon || paths.isEmpty()) return;
		List<ByteBuffer> buffers = new ArrayList<>();
		try {
			if (Minecraft.ON_OSX) {
				Path largest = Paths.get(paths.iterator().next());
				MacosUtil.loadIcon(() -> Files.newInputStream(largest));
				return;
			}
			// The system chooses the best size and scales it
			try (GLFWImage.Buffer images = GLFWImage.malloc(paths.size())) {
				int i = 0;
				for (String path : paths) {
					try (InputStream stream = Files.newInputStream(Paths.get(path)); NativeImage image = NativeImage.read(stream)) {
						ByteBuffer pixels = MemoryUtil.memAlloc(image.getWidth() * image.getHeight() * 4);
						buffers.add(pixels);
						pixels.asIntBuffer().put(image.getPixelsRGBA());
						images.position(i++);
						images.width(image.getWidth());
						images.height(image.getHeight());
						images.pixels(pixels);
					}
				}
				images.position(0);
				GLFW.glfwSetWindowIcon(Minecraft.getInstance().getWindow().getWindow(), images);
			}
		} catch (Exception e) {
			RandomPatches.logger.error("Could not load the window icon", e);
		} finally {
			buffers.forEach(MemoryUtil::memFree);
		}
	}
}
