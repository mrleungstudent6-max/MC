package lumien.custommainmenu.gui;

import lumien.custommainmenu.compat.Compat;
import lumien.custommainmenu.compat.Gfx;
import lumien.custommainmenu.config.MenuConfig;
import lumien.custommainmenu.config.Options;

final class MenuLabel {
	private final MenuScreen menu;
	private final MenuConfig.Label config;
	private final int posX;
	private final int posY;
	private boolean hovered;
	/** Where each line was drawn, as {left, top, right, bottom} on the screen. */
	private float[][] areas = new float[0][];

	MenuLabel(MenuScreen menu, MenuConfig.Label config, int posX, int posY) {
		this.menu = menu;
		this.config = config;
		this.posX = posX;
		this.posY = posY;
	}

	void draw(Gfx gfx, int mouseX, int mouseY) {
		areas = layout(gfx, config.text.display().split("\n"));
		boolean now = isOver(mouseX, mouseY);
		if (now && !hovered && config.hoverSound != null && Options.SOUNDS.get()) Compat.playSound(config.hoverSound);
		hovered = now;
		String[] lines = (hovered ? config.hoverText : config.text).display().split("\n");
		gfx.push();
		gfx.translate(posX, posY);
		if (config.fontSize != 1) gfx.scale(config.fontSize);
		for (int i = 0; i < lines.length; i++) {
			gfx.text(lines[i], offset(gfx.textWidth(lines[i])), i * gfx.lineHeight(), hovered ? config.hoverColor : config.color, true);
		}
		gfx.pop();
	}

	private float[][] layout(Gfx gfx, String[] lines) {
		float[][] result = new float[lines.length][];
		for (int i = 0; i < lines.length; i++) {
			int width = gfx.textWidth(lines[i]);
			float left = posX + offset(width) * config.fontSize;
			float top = posY + i * gfx.lineHeight() * config.fontSize;
			result[i] = new float[] {left, top, left + width * config.fontSize, top + gfx.lineHeight() * config.fontSize};
		}
		return result;
	}

	private int offset(int width) {
		switch (config.anchor) {
			case MIDDLE: return -width / 2;
			case END: return -width;
			default: return 0;
		}
	}

	private boolean isOver(double x, double y) {
		for (float[] area : areas) if (x >= area[0] && y >= area[1] && x < area[2] && y < area[3]) return true;
		return false;
	}

	boolean click(double x, double y) {
		if (config.action == null || !config.action.available() || !isOver(x, y)) return false;
		Compat.playSound(config.pressSound != null && Options.SOUNDS.get() ? config.pressSound : "minecraft:ui.button.click");
		config.action.run(menu);
		return true;
	}
}
