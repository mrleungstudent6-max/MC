package lumien.custommainmenu.gui;

import lumien.custommainmenu.compat.BaseButton;
import lumien.custommainmenu.compat.Compat;
import lumien.custommainmenu.compat.Gfx;
import lumien.custommainmenu.content.TextSource;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;

/** Small button in the top right corner that opens the config screen. */
public final class ConfigButton extends BaseButton {
	private static final Identifier ICON = Identifier.tryParse("custommainmenu:textures/gui/config.png");
	private static final int SIZE = 20;
	private static final int ICON_SIZE = 16;
	private final Screen parent;

	public ConfigButton(Screen parent, int screenWidth) {
		super(screenWidth - SIZE - 4, 4, SIZE, SIZE, TextSource.format("custommainmenu.config.title"));
		this.parent = parent;
	}

	@Override
	protected void press() {
		Compat.setScreen(new ConfigScreen(parent));
	}

	@Override
	protected void draw(Gfx gfx, int x, int y, boolean hovered) {
		gfx.button(x, y, width, height, true, hovered);
		gfx.image(ICON, x + (SIZE - ICON_SIZE) / 2, y + (SIZE - ICON_SIZE) / 2, ICON_SIZE, ICON_SIZE, 0, 0, 1, 1, 1);
	}
}
