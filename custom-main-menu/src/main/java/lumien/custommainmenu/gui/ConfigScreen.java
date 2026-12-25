package lumien.custommainmenu.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import lumien.custommainmenu.CustomMainMenu;
import lumien.custommainmenu.compat.BaseButton;
import lumien.custommainmenu.compat.BaseScreen;
import lumien.custommainmenu.compat.Compat;
import lumien.custommainmenu.compat.Gfx;
import lumien.custommainmenu.config.MenuConfigs;
import lumien.custommainmenu.config.Options;
import lumien.custommainmenu.content.TextSource;
import net.minecraft.client.gui.screens.Screen;

/** Switches for the whole mod and each part of the menus. */
public final class ConfigScreen extends BaseScreen {
	private static final int TOP = 30;
	private static final int ROW = 23;
	private static final int GAP = 6;
	private static final int MAX_BUTTON_WIDTH = 180;

	private final Screen parent;
	private final List<TextButton> buttons = new ArrayList<>();

	public ConfigScreen(Screen parent) {
		super(TextSource.format("custommainmenu.config.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		buttons.clear();
		int buttonWidth = Math.min(MAX_BUTTON_WIDTH, (width - 3 * GAP) / 2);
		int left = width / 2 - buttonWidth - GAP / 2;
		int right = width / 2 + GAP / 2;
		Options[] options = Options.values();
		for (int i = 0; i < options.length; i++) {
			Options option = options[i];
			String key = "custommainmenu.option." + option.key();
			add(new TextButton(i % 2 == 0 ? left : right, TOP + i / 2 * ROW, buttonWidth, key,
					() -> TextSource.format(key) + ": " + (option.get() ? "\u00a7a" + TextSource.format("options.on") : "\u00a7c" + TextSource.format("options.off")),
					option::toggle));
		}
		int thirdWidth = (2 * buttonWidth + GAP - 2 * GAP) / 3;
		int bottom = height - 25;
		add(new TextButton(left, bottom, thirdWidth, "custommainmenu.config.reload", null, CustomMainMenu::reload));
		add(new TextButton(left + thirdWidth + GAP, bottom, thirdWidth, "custommainmenu.config.folder", null,
				() -> Compat.openFolder(MenuConfigs.folder().toFile())));
		add(new TextButton(left + 2 * (thirdWidth + GAP), bottom, thirdWidth, "gui.done", null, this::onClose));
	}

	private void add(TextButton button) {
		buttons.add(button);
		addButton(button);
	}

	@Override
	public void onClose() {
		Compat.setScreen(parent);
	}

	/** Also runs when the screen is left in any other way. */
	@Override
	public void removed() {
		Options.save();
	}

	@Override
	protected void drawBehind(Gfx gfx, int mouseX, int mouseY) {
		drawVanillaBackground(gfx);
		gfx.centeredText(TextSource.format("custommainmenu.config.title"), width / 2, 12, -1, true);
	}

	@Override
	protected void drawFront(Gfx gfx, int mouseX, int mouseY) {
		if (CustomMainMenu.showLoadError()) gfx.centeredText(TextSource.format("custommainmenu.load_error"), width / 2, height - 37, 0xFFFF5555, true);
		for (TextButton button : buttons) {
			String key = button.key + ".tooltip";
			String tooltip = TextSource.format(key);
			if (button.hovered() && !tooltip.equals(key)) Tooltips.draw(gfx, tooltip, mouseX, mouseY, width, height);
		}
	}

	private static final class TextButton extends BaseButton {
		private static final int HEIGHT = 20;
		private final String key;
		private final Supplier<String> text;
		private final Runnable action;

		TextButton(int x, int y, int width, String key, Supplier<String> text, Runnable action) {
			super(x, y, width, HEIGHT, TextSource.format(key));
			this.key = key;
			this.text = text != null ? text : () -> TextSource.format(key);
			this.action = action;
		}

		@Override
		protected void press() {
			action.run();
			setMessage(Compat.literal(text.get()));
		}

		@Override
		protected void draw(Gfx gfx, int x, int y, boolean hovered) {
			gfx.button(x, y, width, height, true, hovered);
			gfx.centeredText(text.get(), x + width / 2, y + (height - 8) / 2, hovered ? 0xFFFFA0 : 0xE0E0E0, true);
		}
	}
}
