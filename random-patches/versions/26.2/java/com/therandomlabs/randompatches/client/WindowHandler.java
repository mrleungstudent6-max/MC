package com.therandomlabs.randompatches.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.config.RPConfig;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.resources.language.I18n;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

public final class WindowHandler {
	private static boolean loaded;

	private WindowHandler() {}

	/** Null = use the title of vanilla. */
	public static String title() {
		try {
			return WindowTitle.get(activity());
		} catch (RuntimeException e) {
			// The first title is needed before the mods are loaded, it is updated afterwards
			if (loaded) RandomPatches.logger.error("Could not create the window title", e);
			return null;
		}
	}

	private static String activity() {
		Minecraft minecraft = Minecraft.getInstance();
		ClientPacketListener connection = minecraft.getConnection();
		if (connection == null || !connection.getConnection().isConnected()) return null;
		ServerData server = minecraft.getCurrentServer();
		if (minecraft.getSingleplayerServer() != null && !minecraft.getSingleplayerServer().isPublished()) return I18n.get("title.singleplayer");
		if (server != null && server.isRealm()) return I18n.get("title.multiplayer.realms");
		if (minecraft.getSingleplayerServer() != null || server != null && server.isLan()) return I18n.get("title.multiplayer.lan");
		return I18n.get("title.multiplayer.other");
	}

	/** Called when the game is loaded and after the config was changed. */
	public static void apply() {
		loaded = true;
		Minecraft minecraft = Minecraft.getInstance();
		minecraft.updateTitle();
		if (RandomPatches.config().window.customIcon) setIcon(minecraft.getWindow().handle());
	}

	private static void setIcon(long window) {
		RPConfig.Window config = RandomPatches.config().window;
		Set<String> paths = new LinkedHashSet<>(List.of(config.icon16, config.icon32, config.icon256));
		paths.remove("");
		if (paths.isEmpty() || GLFW.glfwGetPlatform() == GLFW.GLFW_PLATFORM_COCOA || GLFW.glfwGetPlatform() == GLFW.GLFW_PLATFORM_WAYLAND) return;
		List<ByteBuffer> buffers = new ArrayList<>();
		try (MemoryStack stack = MemoryStack.stackPush()) {
			GLFWImage.Buffer icons = GLFWImage.malloc(paths.size(), stack);
			for (String path : paths) {
				Path file = Minecraft.getInstance().gameDirectory.toPath().resolve(path.replace('\\', '/'));
				try (InputStream stream = Files.newInputStream(file); NativeImage image = NativeImage.read(stream)) {
					ByteBuffer pixels = MemoryUtil.memAlloc(image.getWidth() * image.getHeight() * 4);
					buffers.add(pixels);
					pixels.asIntBuffer().put(image.getPixelsABGR());
					icons.position(buffers.size() - 1).width(image.getWidth()).height(image.getHeight()).pixels(pixels);
				}
			}
			GLFW.glfwSetWindowIcon(window, icons.position(0));
		} catch (Exception e) {
			RandomPatches.logger.error("Could not load the window icon", e);
		} finally {
			buffers.forEach(MemoryUtil::memFree);
		}
	}
}
