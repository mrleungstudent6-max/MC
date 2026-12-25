package com.therandomlabs.randompatches.client;

import com.mojang.blaze3d.platform.MacosUtil;
import com.mojang.blaze3d.platform.NativeImage;
import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.config.RPConfig;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.resources.language.I18n;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

public final class ClientHandler {
	private ClientHandler() {}

	public static void onGameStarted() {
		if (RandomPatches.config().client.contributorCapes) ContributorCapes.download();
		updateIcon();
	}

	public static void onConfigChanged() {
		Minecraft minecraft = Minecraft.getInstance();
		minecraft.updateTitle();
		updateIcon();
		if (minecraft.level != null) minecraft.levelRenderer.allChanged(); // for cauldrons and bamboo
	}

	public static String windowTitle() {
		Minecraft minecraft = Minecraft.getInstance();
		ClientPacketListener connection = minecraft.getConnection();
		if (connection == null || !connection.getConnection().isConnected()) return WindowTitle.get(null);
		ServerData server = minecraft.getCurrentServer();
		String key;
		if (minecraft.getSingleplayerServer() != null && !minecraft.getSingleplayerServer().isPublished()) key = "title.singleplayer";
		else if (server != null && server.isRealm()) key = "title.multiplayer.realms";
		else if (minecraft.getSingleplayerServer() == null && (server == null || !server.isLan())) key = "title.multiplayer.other";
		else key = "title.multiplayer.lan";
		return WindowTitle.get(I18n.get(key));
	}

	private static String firstSet(String... paths) {
		for (String path : paths) if (!path.isEmpty()) return path;
		return "";
	}

	/** Without a path, the icon of the game stays. */
	private static void updateIcon() {
		RPConfig.Window config = RandomPatches.config().window;
		String small = firstSet(config.icon16, config.icon256, config.icon32), medium = firstSet(config.icon32, config.icon256, config.icon16),
				large = firstSet(config.icon256, config.icon32, config.icon16);
		if (!config.customIcon || small.isEmpty()) return;
		try {
			int platform = GLFW.glfwGetPlatform();
			if (platform == GLFW.GLFW_PLATFORM_COCOA) MacosUtil.loadIcon(() -> Files.newInputStream(Path.of(large)));
			else if (platform == GLFW.GLFW_PLATFORM_WIN32 || platform == GLFW.GLFW_PLATFORM_X11) setIcons(small, medium);
		} catch (IOException | RuntimeException e) {
			RandomPatches.logger.error("Could not load the window icon", e);
		}
	}

	private static void setIcons(String... paths) throws IOException {
		ByteBuffer[] pixels = new ByteBuffer[paths.length];
		try (MemoryStack stack = MemoryStack.stackPush()) {
			GLFWImage.Buffer icons = GLFWImage.malloc(paths.length, stack);
			for (int i = 0; i < paths.length; i++) {
				try (InputStream in = Files.newInputStream(Path.of(paths[i])); NativeImage image = NativeImage.read(in)) {
					pixels[i] = MemoryUtil.memAlloc(image.getWidth() * image.getHeight() * 4);
					pixels[i].asIntBuffer().put(image.getPixelsRGBA());
					icons.position(i).width(image.getWidth()).height(image.getHeight()).pixels(pixels[i]);
				}
			}
			GLFW.glfwSetWindowIcon(Minecraft.getInstance().getWindow().getWindow(), icons.position(0));
		} finally {
			for (ByteBuffer buffer : pixels) MemoryUtil.memFree(buffer);
		}
	}
}
