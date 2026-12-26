package lumien.custommainmenu;

import lumien.custommainmenu.config.MenuConfig;
import lumien.custommainmenu.config.MenuConfigs;
import lumien.custommainmenu.config.Options;
import lumien.custommainmenu.gui.MenuScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class CustomMainMenu {
	public static final String ID = "custommainmenu";
	public static final Logger LOG = LogManager.getLogger("CustomMainMenu");
	private static final long ERROR_DISPLAY_MS = 5000;

	private static MenuConfigs menus = new MenuConfigs();
	private static long errorTime;

	private CustomMainMenu() {}

	/** Called once by the loader entry point, on the client only. */
	public static void init() {
		Options.load();
		reload();
	}

	/** Reads all menu files again. When one is broken, the menus that are already loaded stay in use. */
	public static void reload() {
		MenuConfigs loaded = new MenuConfigs();
		try {
			loaded.load();
			errorTime = 0;
		} catch (Exception e) {
			LOG.error("Error while loading the menu files", e);
			errorTime = System.currentTimeMillis();
			loaded.close();
			if (menus.get(MenuConfigs.MAIN) != null) return;
			loaded = new MenuConfigs();
			loaded.loadBuiltIn();
		}
		menus.close();
		menus = loaded;
	}

	public static MenuConfig menu(String name) {
		return menus.get(name);
	}

	public static boolean showLoadError() {
		return errorTime != 0 && System.currentTimeMillis() - errorTime < ERROR_DISPLAY_MS;
	}

	/** Decides which screen opens when the game asks for {@code screen}; null means "back to the game or title". */
	public static Screen replaceScreen(Screen screen) {
		if (screen instanceof MenuScreen) {
			return Options.ENABLED.get() ? screen : new TitleScreen();
		}
		boolean title = screen instanceof TitleScreen || screen == null && Minecraft.getInstance().level == null;
		if (title && Options.ENABLED.get() && menu(MenuConfigs.MAIN) != null) return new MenuScreen(MenuConfigs.MAIN);
		return screen;
	}
}
