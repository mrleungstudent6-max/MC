package lumien.custommainmenu.gui;

import lumien.custommainmenu.compat.Gfx;
import lumien.custommainmenu.content.TextSource;

final class Tooltips {
	private static final int BACKGROUND = 0xF0100010;
	private static final int BORDER_TOP = 0x505000FF;
	private static final int BORDER_BOTTOM = 0x5028007F;
	private static final int LINE = 10;

	private Tooltips() {}

	static void draw(Gfx gfx, String text, int mouseX, int mouseY, int screenWidth, int screenHeight) {
		String[] lines = text.split("\n");
		int width = 0;
		for (int i = 0; i < lines.length; i++) {
			lines[i] = TextSource.format(lines[i]);
			width = Math.max(width, gfx.textWidth(lines[i]));
		}
		int height = lines.length * LINE - 2;
		int x = mouseX + 12;
		int y = mouseY - 12;
		if (x + width + 4 > screenWidth) x = Math.max(4, mouseX - 16 - width);
		y = Math.max(4, Math.min(y, screenHeight - height - 6));
		gfx.push();
		gfx.toFront();
		gfx.fill(x - 3, y - 4, width + 6, height + 8, BACKGROUND);
		gfx.fill(x - 4, y - 3, 1, height + 6, BACKGROUND);
		gfx.fill(x + width + 3, y - 3, 1, height + 6, BACKGROUND);
		gfx.fill(x - 3, y - 3, width + 6, 1, BORDER_TOP);
		gfx.fill(x - 3, y + height + 2, width + 6, 1, BORDER_BOTTOM);
		gfx.gradient(x - 3, y - 2, 1, height + 4, BORDER_TOP, BORDER_BOTTOM);
		gfx.gradient(x + width + 2, y - 2, 1, height + 4, BORDER_TOP, BORDER_BOTTOM);
		for (int i = 0; i < lines.length; i++) gfx.text(lines[i], x, y + i * LINE, -1, true);
		gfx.pop();
	}
}
