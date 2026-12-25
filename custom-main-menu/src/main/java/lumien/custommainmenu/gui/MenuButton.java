package lumien.custommainmenu.gui;

import lumien.custommainmenu.compat.BaseButton;
import lumien.custommainmenu.compat.Compat;
import lumien.custommainmenu.compat.Gfx;
import lumien.custommainmenu.config.MenuConfig;
import lumien.custommainmenu.config.Options;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.resources.Identifier;

final class MenuButton extends BaseButton {
	private static final int DISABLED_COLOR = 0xA0A0A0;

	private final MenuScreen menu;
	private final MenuConfig.Button config;
	private final AbstractButton wrapped;

	MenuButton(MenuScreen menu, MenuConfig.Button config, AbstractButton wrapped, int x, int y) {
		super(x, y, config.width, config.height, config.text.display().isEmpty() ? config.name : config.text.display());
		this.menu = menu;
		this.config = config;
		this.wrapped = wrapped;
		if (wrapped != null) {
			active = wrapped.active;
			visible = Compat.isVisible(wrapped);
		} else if (config.action != null) active = config.action.available();
	}

	String tooltip() {
		if (!active && wrapped == null) return "custommainmenu.needs_modmenu";
		return config.tooltip == null ? null : config.tooltip.get();
	}

	@Override
	protected void press() {
		if (wrapped != null) Compat.press(wrapped);
		else if (config.action != null) config.action.run(menu);
	}

	@Override
	protected void hoverStarted() {
		if (config.hoverSound != null && Options.SOUNDS.get()) Compat.playSound(config.hoverSound);
	}

	@Override
	protected String pressSound() {
		return Options.SOUNDS.get() ? config.pressSound : null;
	}

	@Override
	protected void draw(Gfx gfx, int x, int y, boolean hovered) {
		boolean highlighted = hovered && active;
		if (config.texture != null) {
			Identifier texture = config.texture.id();
			float textureWidth = config.texture.width();
			float textureHeight = config.texture.height();
			if (texture != null && textureWidth > 0 && textureHeight > 0) {
				// The highlighted state is below the normal one
				float v = highlighted ? config.imageHeight : 0;
				gfx.image(texture, x, y, width, height, 0, v / textureHeight, config.imageWidth / textureWidth, (v + config.imageHeight) / textureHeight, 1);
			}
		} else if (config.name.equals("language")) gfx.languageButton(x, y, width, height, highlighted);
		else gfx.button(x, y, width, height, active, highlighted);
		int color = !active ? DISABLED_COLOR : hovered ? config.hoverTextColor : config.normalTextColor;
		String text = (highlighted ? config.hoverText : config.text).display();
		gfx.centeredText(text, x + width / 2 + config.textOffsetX, y + (height - 8) / 2 + config.textOffsetY, color, config.shadow);
	}
}
