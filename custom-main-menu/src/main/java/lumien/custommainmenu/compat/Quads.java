package lumien.custommainmenu.compat;

import java.util.Arrays;

/** Textured, coloured quads. Corners go counter-clockwise on the screen: top left, bottom left, bottom right, top right. */
public final class Quads {
	private static final int FLOATS = 4;
	private float[] vertices = new float[4 * 4 * FLOATS];
	private int[] colors = new int[4 * 4];
	private int count;

	public Quads vertex(float x, float y, float u, float v, int argb) {
		if (count == colors.length) {
			colors = Arrays.copyOf(colors, count * 2);
			vertices = Arrays.copyOf(vertices, vertices.length * 2);
		}
		int i = count * FLOATS;
		vertices[i] = x;
		vertices[i + 1] = y;
		vertices[i + 2] = u;
		vertices[i + 3] = v;
		colors[count++] = argb;
		return this;
	}

	public Quads rect(float x, float y, float width, float height, float u0, float v0, float u1, float v1, int argb) {
		return vertex(x, y, u0, v0, argb).vertex(x, y + height, u0, v1, argb)
				.vertex(x + width, y + height, u1, v1, argb).vertex(x + width, y, u1, v0, argb);
	}

	public int count() {
		return count;
	}

	public float x(int i) {
		return vertices[i * FLOATS];
	}

	public float y(int i) {
		return vertices[i * FLOATS + 1];
	}

	public float u(int i) {
		return vertices[i * FLOATS + 2];
	}

	public float v(int i) {
		return vertices[i * FLOATS + 3];
	}

	public int color(int i) {
		return colors[i];
	}
}
