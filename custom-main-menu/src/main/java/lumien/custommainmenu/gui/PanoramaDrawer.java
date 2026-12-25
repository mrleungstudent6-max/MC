package lumien.custommainmenu.gui;

import lumien.custommainmenu.compat.Gfx;
import lumien.custommainmenu.compat.Quads;
import lumien.custommainmenu.config.MenuConfig;
import lumien.custommainmenu.config.Options;
import net.minecraft.resources.Identifier;

/**
 * Draws the inside of a cube made of six textures. The perspective is computed here and drawn as flat quads,
 * so it works with any texture and does not depend on the renderer of the Minecraft version.
 */
final class PanoramaDrawer {
	private static final double FIELD_OF_VIEW = 85;
	/** Each side is split into CELLS x CELLS quads to hide that the texture is not perspective-correct inside a quad. */
	private static final int CELLS = 16;
	private static final double NEAR = 0.05;
	private static final int BLUR_PASSES = 10;
	private static final float BLUR_RADIUS = 2.5F;
	/** Rotation of the sides as {around x, around y}, in quarter turns. */
	private static final int[][] SIDES = {{0, 0}, {0, 1}, {0, 2}, {0, -1}, {1, 0}, {-1, 0}};

	private PanoramaDrawer() {}

	static void draw(Gfx gfx, MenuConfig.Panorama panorama, int width, int height) {
		double time = panorama.time();
		double pitch = Math.toRadians(Math.sin(time / 400) * 25 + 20);
		double yaw = Math.toRadians(-time * 0.1);
		boolean blur = panorama.blur && Options.PANORAMA_BLUR.get();
		int passes = blur ? BLUR_PASSES : 1;
		for (int side = 0; side < SIDES.length; side++) {
			// Without this check a texture that is still loading would be drawn as missing
			if (panorama.sides[side].id() == null) return;
		}
		double[][][] sides = new double[SIDES.length][][];
		for (int side = 0; side < SIDES.length; side++) sides[side] = project(SIDES[side], pitch, yaw, width, height);
		for (int pass = 0; pass < passes; pass++) {
			// Every pass counts the same in the result: 1, 1/2, 1/3, ...
			int color = 255 / (pass + 1) << 24 | 0xFFFFFF;
			double angle = pass * 2.4; // golden angle, spreads the passes evenly over the disc
			float radius = blur ? BLUR_RADIUS * (float) Math.sqrt(pass / (double) passes) : 0;
			float offsetX = (float) Math.cos(angle) * radius;
			float offsetY = (float) Math.sin(angle) * radius;
			for (int side = 0; side < SIDES.length; side++) {
				Identifier texture = panorama.sides[side].id();
				gfx.quads(texture, quads(sides[side], offsetX, offsetY, color, width, height));
			}
		}
	}

	/** Screen position of every grid point of a side; null for points behind the camera. */
	private static double[][] project(int[] rotation, double pitch, double yaw, int width, int height) {
		double focal = height / 2.0 / Math.tan(Math.toRadians(FIELD_OF_VIEW / 2));
		double[][] points = new double[(CELLS + 1) * (CELLS + 1)][];
		for (int row = 0; row <= CELLS; row++) {
			for (int column = 0; column <= CELLS; column++) {
				double[] p = {column * 2.0 / CELLS - 1, row * 2.0 / CELLS - 1, 1};
				rotateX(p, rotation[0] * Math.PI / 2);
				rotateY(p, rotation[1] * Math.PI / 2);
				rotateY(p, yaw);
				rotateX(p, pitch);
				if (p[2] > NEAR) points[row * (CELLS + 1) + column] = new double[] {width / 2.0 + focal * p[0] / p[2], height / 2.0 + focal * p[1] / p[2]};
			}
		}
		return points;
	}

	private static Quads quads(double[][] points, float offsetX, float offsetY, int color, int width, int height) {
		Quads quads = new Quads();
		for (int row = 0; row < CELLS; row++) {
			for (int column = 0; column < CELLS; column++) {
				int index = row * (CELLS + 1) + column;
				double[][] corners = {points[index], points[index + CELLS + 1], points[index + CELLS + 2], points[index + 1]};
				if (!visible(corners, width, height)) continue;
				for (int i = 0; i < 4; i++) {
					float u = (column + (i >= 2 ? 1 : 0)) / (float) CELLS;
					float v = (row + (i == 1 || i == 2 ? 1 : 0)) / (float) CELLS;
					quads.vertex((float) corners[i][0] + offsetX, (float) corners[i][1] + offsetY, u, v, color);
				}
			}
		}
		return quads;
	}

	private static boolean visible(double[][] corners, int width, int height) {
		double left = Double.MAX_VALUE, top = Double.MAX_VALUE, right = -Double.MAX_VALUE, bottom = -Double.MAX_VALUE;
		for (double[] corner : corners) {
			if (corner == null) return false;
			left = Math.min(left, corner[0]);
			right = Math.max(right, corner[0]);
			top = Math.min(top, corner[1]);
			bottom = Math.max(bottom, corner[1]);
		}
		return right >= -BLUR_RADIUS && bottom >= -BLUR_RADIUS && left <= width + BLUR_RADIUS && top <= height + BLUR_RADIUS;
	}

	private static void rotateX(double[] p, double angle) {
		double sin = Math.sin(angle), cos = Math.cos(angle), y = p[1];
		p[1] = y * cos - p[2] * sin;
		p[2] = y * sin + p[2] * cos;
	}

	private static void rotateY(double[] p, double angle) {
		double sin = Math.sin(angle), cos = Math.cos(angle), x = p[0];
		p[0] = x * cos + p[2] * sin;
		p[2] = p[2] * cos - x * sin;
	}
}
