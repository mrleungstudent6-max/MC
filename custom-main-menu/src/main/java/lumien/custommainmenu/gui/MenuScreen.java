package lumien.custommainmenu.gui;

import java.util.ArrayList;
import java.util.List;
import lumien.custommainmenu.CustomMainMenu;
import lumien.custommainmenu.compat.BaseScreen;
import lumien.custommainmenu.compat.Compat;
import lumien.custommainmenu.compat.Gfx;
import lumien.custommainmenu.config.MenuConfig;
import lumien.custommainmenu.config.MenuConfigs;
import lumien.custommainmenu.config.Options;
import lumien.custommainmenu.content.Action;
import lumien.custommainmenu.content.TextSource;
import lumien.custommainmenu.content.Texture;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.Identifier;

/** A menu described by a json file. */
public final class MenuScreen extends BaseScreen {
	/** Text of the button that TmCrashes adds to the normal title screen. */
	private static final String TMCRASHES = "TmCrashes";
	private static final int BLACK = 0xFF000000;

	private final String name;
	private MenuConfig config;
	private final List<MenuLabel> labels = new ArrayList<>();
	private final List<MenuButton> buttons = new ArrayList<>();

	public MenuScreen(String name) {
		super(name);
		this.name = name;
	}

	@Override
	protected void init() {
		config = CustomMainMenu.menu(name);
		if (config == null) config = CustomMainMenu.menu(MenuConfigs.MAIN);
		labels.clear();
		buttons.clear();
		TitleScreen title = null;
		boolean tmCrashes = name.equals(MenuConfigs.MAIN) && Options.TMCRASHES_BUTTON.get();
		for (MenuConfig.Button button : config.buttons) {
			AbstractButton wrapped = null;
			if (button.wrapped != null) {
				if (button.wrapped.equals(TMCRASHES)) {
					if (!Options.TMCRASHES_BUTTON.get()) continue;
					tmCrashes = false; // the menu file places it
				}
				if (title == null) title = createTitle();
				wrapped = findButton(title, button.wrapped);
				if (wrapped == null) {
					CustomMainMenu.LOG.debug("The title screen has no button {}", button.wrapped);
					continue;
				}
			}
			MenuButton widget = new MenuButton(this, button, wrapped, button.x(width), button.y(height));
			buttons.add(widget);
			addButton(widget);
		}
		if (tmCrashes) {
			AbstractButton button = findButton(title != null ? title : createTitle(), TMCRASHES);
			if (button != null) addButton(button);
		}
		for (MenuConfig.Label label : config.labels) labels.add(new MenuLabel(this, label, label.x(width), label.y(height)));
		if (Options.CONFIG_BUTTON.get()) addButton(new ConfigButton(this, width));
	}

	private TitleScreen createTitle() {
		TitleScreen title = new TitleScreen();
		Compat.initScreen(title, width, height);
		return title;
	}

	/** Finds a button of the normal title screen, including those of other mods, by its text or 1.12 id. */
	private static AbstractButton findButton(TitleScreen title, String id) {
		String wanted = TextSource.format(legacyButton(id));
		for (GuiEventListener widget : title.children()) {
			if (widget instanceof AbstractButton && ((AbstractButton) widget).getMessage().getString().equals(wanted)) return (AbstractButton) widget;
		}
		return null;
	}

	private static String legacyButton(String id) {
		switch (id) {
			case "0": return "menu.options";
			case "1": return "menu.singleplayer";
			case "2": return "menu.multiplayer";
			case "4": return "menu.quit";
			case "6": return "fml.menu.mods";
			case "14": return "menu.online";
			default: return id;
		}
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return !name.equals(MenuConfigs.MAIN);
	}

	@Override
	protected void drawBehind(Gfx gfx, int mouseX, int mouseY) {
		MenuConfig.Panorama panorama = Options.PANORAMA.get() ? config.panorama : null;
		gfx.fill(0, 0, width, height, BLACK);
		if (panorama != null) {
			PanoramaDrawer.draw(gfx, panorama, width, height);
			if (panorama.gradient && Options.PANORAMA_GRADIENT.get()) {
				gfx.gradient(0, 0, width, height, 0x80FFFFFF, 0x00FFFFFF);
				gfx.gradient(0, 0, width, height, 0x00000000, 0x80000000);
			}
		}
		if (config.background != null && Options.BACKGROUND.get()) drawBackground(gfx, config.background);
		if (Options.IMAGES.get()) for (MenuConfig.Image image : config.images) drawImage(gfx, image, mouseX, mouseY);
		if (config.splash != null && Options.SPLASH_TEXT.get()) drawSplash(gfx, config.splash);
		if (Options.LABELS.get()) for (MenuLabel label : labels) label.draw(gfx, mouseX, mouseY);
	}

	private void drawBackground(Gfx gfx, MenuConfig.Background background) {
		if (background.options) {
			drawVanillaBackground(gfx);
			return;
		}
		MenuConfig.Slideshow slideshow = background.slideshow();
		if (slideshow == null) {
			if (background.image != null) drawBackground(gfx, background.image, background.mode, 1);
			return;
		}
		drawBackground(gfx, slideshow.current(), background.mode, 1);
		if (slideshow.fade() > 0) drawBackground(gfx, slideshow.next(), background.mode, slideshow.fade());
	}

	private void drawBackground(Gfx gfx, Texture texture, MenuConfig.Mode mode, float alpha) {
		Identifier id = texture.id();
		int imageWidth = texture.width();
		int imageHeight = texture.height();
		if (id == null || imageWidth <= 0 || imageHeight <= 0) return;
		switch (mode) {
			case STRETCH:
				gfx.image(id, 0, 0, width, height, 0, 0, 1, 1, alpha);
				break;
			case CENTER:
				gfx.image(id, (width - imageWidth) / 2, (height - imageHeight) / 2, imageWidth, imageHeight, 0, 0, 1, 1, alpha);
				break;
			case TILE:
				for (int x = 0; x < width; x += imageWidth) {
					for (int y = 0; y < height; y += imageHeight) gfx.image(id, x, y, imageWidth, imageHeight, 0, 0, 1, 1, alpha);
				}
				break;
			default:
				// The image covers the whole screen, starting at the top left corner
				float scale = Math.max(width / (float) imageWidth, height / (float) imageHeight);
				gfx.image(id, 0, 0, width, height, 0, 0, width / (imageWidth * scale), height / (imageHeight * scale), alpha);
		}
	}

	private void drawImage(Gfx gfx, MenuConfig.Image image, int mouseX, int mouseY) {
		int x = image.x(width);
		int y = image.y(height);
		if (image.slideshow != null) {
			drawImage(gfx, image, image.slideshow.current(), x, y, 1);
			if (image.slideshow.fade() > 0) drawImage(gfx, image, image.slideshow.next(), x, y, image.slideshow.fade());
			return;
		}
		boolean hovered = mouseX >= x && mouseX <= x + image.width && mouseY >= y && mouseY <= y + image.height;
		drawImage(gfx, image, hovered && image.hoverImage != null ? image.hoverImage : image.image, x, y, 1);
	}

	private static void drawImage(Gfx gfx, MenuConfig.Image image, Texture texture, int x, int y, float alpha) {
		Identifier id = texture.id();
		if (id != null) gfx.image(id, x, y, image.width, image.height, 0, 0, 1, 1, alpha);
	}

	private void drawSplash(Gfx gfx, MenuConfig.SplashText splash) {
		String text = splash.current();
		if (text.isEmpty()) return;
		gfx.push();
		gfx.translate(splash.x(width), splash.y(height));
		gfx.rotate(-20);
		double pulse = Math.abs(Math.sin(System.currentTimeMillis() % 1000 / 1000.0 * Math.PI * 2) * 0.1);
		gfx.scale((float) (1.8 - pulse) * 100 / (gfx.textWidth(text) + 32));
		gfx.centeredText(text, 0, -8, splash.color, true);
		gfx.pop();
	}

	@Override
	protected void drawFront(Gfx gfx, int mouseX, int mouseY) {
		if (CustomMainMenu.showLoadError()) gfx.text(TextSource.format("custommainmenu.load_error"), 2, 80, 0xFFFF0000, true);
		if (!Options.TOOLTIPS.get()) return;
		for (MenuButton button : buttons) {
			String tooltip = button.hovered() ? button.tooltip() : null;
			if (tooltip != null) Tooltips.draw(gfx, tooltip, mouseX, mouseY, width, height);
		}
	}

	@Override
	protected boolean clicked(double mouseX, double mouseY) {
		if (!Options.LABELS.get()) return false;
		for (MenuLabel label : labels) if (label.click(mouseX, mouseY)) return true;
		return false;
	}

	@Override
	protected boolean reloadPressed() {
		if (!Options.RELOAD_HOTKEY.get()) return false;
		Action.refresh();
		return true;
	}
}
