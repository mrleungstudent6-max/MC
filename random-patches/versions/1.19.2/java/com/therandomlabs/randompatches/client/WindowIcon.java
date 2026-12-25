package com.therandomlabs.randompatches.client;

import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.config.RPConfig;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.system.MemoryUtil;

/** The custom window icon. Without a path, the icon of the game stays. */
public final class WindowIcon {
	private WindowIcon() {}

	public static void update() {
		RPConfig.Window config = RandomPatches.config().window;
		if (!config.customIcon || Minecraft.ON_OSX) return; // macOS windows have no icon
		String icon16 = first(config.icon16, config.icon256, config.icon32), icon32 = first(config.icon32, config.icon256, config.icon16);
		if (icon16.isEmpty()) return;
		ByteBuffer pixels16 = null, pixels32 = null;
		try (GLFWImage.Buffer icons = GLFWImage.malloc(2)) {
			pixels16 = read(icon16, 16);
			pixels32 = read(icon32, 32);
			icons.position(0).width(16).height(16).pixels(pixels16);
			icons.position(1).width(32).height(32).pixels(pixels32);
			icons.position(0);
			GLFW.glfwSetWindowIcon(Minecraft.getInstance().getWindow().getWindow(), icons);
		} catch (IOException | RuntimeException e) {
			RandomPatches.logger.error("Could not load the window icon", e);
		} finally {
			MemoryUtil.memFree(pixels16);
			MemoryUtil.memFree(pixels32);
		}
	}

	private static String first(String... paths) {
		for (String path : paths) if (!path.trim().isEmpty()) return path.trim().replace('\\', '/');
		return "";
	}

	/** RGBA, scaled to the size */
	private static ByteBuffer read(String path, int size) throws IOException {
		BufferedImage image = ImageIO.read(new File(path));
		if (image == null) throw new IOException("Not an image: " + path);
		if (image.getWidth() != size || image.getHeight() != size) {
			BufferedImage scaled = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
			Graphics2D graphics = scaled.createGraphics();
			graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
			graphics.drawImage(image, 0, 0, size, size, null);
			graphics.dispose();
			image = scaled;
		}
		ByteBuffer buffer = MemoryUtil.memAlloc(size * size * 4);
		for (int y = 0; y < size; y++) for (int x = 0; x < size; x++) {
			int argb = image.getRGB(x, y);
			buffer.put((byte) (argb >> 16)).put((byte) (argb >> 8)).put((byte) argb).put((byte) (argb >>> 24));
		}
		buffer.flip();
		return buffer;
	}
}
