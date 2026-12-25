package lumien.custommainmenu.content;

import com.google.gson.JsonObject;
import java.io.File;
import java.io.IOException;
import java.util.Locale;
import lumien.custommainmenu.CustomMainMenu;
import lumien.custommainmenu.compat.Compat;
import lumien.custommainmenu.gui.ConfigScreen;
import lumien.custommainmenu.gui.MenuScreen;
import lumien.custommainmenu.loader.LoaderHooks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** What happens when a button or label is clicked. */
public interface Action {
	void run(MenuScreen menu);

	/** False when the action cannot work here, for example the mod list on Fabric without Mod Menu. */
	default boolean available() {
		return true;
	}

	static Action of(JsonObject json) {
		String type = json.get("type").getAsString();
		switch (type.toLowerCase(Locale.ROOT)) {
			case "openlink": {
				String link = json.get("link").getAsString();
				return menu -> Compat.openLink(menu, Placeholders.replace(link));
			}
			case "loadworld": {
				String folder = json.get("dirName").getAsString();
				return menu -> {
					if (Minecraft.getInstance().getLevelSource().levelExists(folder)) Compat.loadWorld(menu, folder);
					else CustomMainMenu.LOG.error("There is no world in saves/{}", folder);
				};
			}
			case "connecttoserver": {
				String ip = json.get("ip").getAsString();
				String name = json.has("serverName") ? json.get("serverName").getAsString() : "Minecraft Server";
				return menu -> Compat.connect(menu, name, ip);
			}
			case "opengui":
				return openGui(json.get("gui").getAsString());
			case "quit":
				return menu -> Minecraft.getInstance().stop();
			case "refresh":
				return menu -> refresh();
			case "openfolder": {
				String folder = json.get("folderName").getAsString();
				return menu -> openFolder(folder);
			}
			case "openmodconfig": {
				String mod = json.get("modid").getAsString();
				return menu -> {
					Screen screen = mod.equals(CustomMainMenu.ID) ? new ConfigScreen(menu) : LoaderHooks.modConfigScreen(mod, menu);
					if (screen != null) Compat.setScreen(screen);
					else CustomMainMenu.LOG.warn("The mod {} has no config screen", mod);
				};
			}
			default:
				CustomMainMenu.LOG.error("Unknown action type {}", type);
				return null;
		}
	}

	static Action openGui(String gui) {
		if (gui.startsWith("custom.")) {
			String name = gui.substring("custom.".length());
			return menu -> {
				if (CustomMainMenu.menu(name) != null) Compat.setScreen(new MenuScreen(name));
				else CustomMainMenu.LOG.error("There is no menu {}.json", name);
			};
		}
		if (gui.equalsIgnoreCase("mods")) {
			return new Action() {
				@Override
				public void run(MenuScreen menu) {
					Compat.setScreen(LoaderHooks.modListScreen(menu));
				}

				@Override
				public boolean available() {
					return LoaderHooks.hasModList();
				}
			};
		}
		return menu -> Compat.openGui(menu, gui.toLowerCase(Locale.ROOT));
	}

	/** Loads the menu files again; with Shift also all resource packs. */
	static void refresh() {
		CustomMainMenu.reload();
		if (Compat.isShiftDown()) Minecraft.getInstance().reloadResourcePacks();
		Compat.setScreen(null);
	}

	/** Only folders inside the game folder can be opened. */
	static void openFolder(String name) {
		try {
			File game = Minecraft.getInstance().gameDirectory.getCanonicalFile();
			File folder = new File(game, name).getCanonicalFile();
			if (folder.toPath().startsWith(game.toPath()) && folder.isDirectory()) Compat.openFolder(folder);
			else CustomMainMenu.LOG.error("Cannot open the folder {}", name);
		} catch (IOException e) {
			CustomMainMenu.LOG.error("Cannot open the folder {}", name, e);
		}
	}
}
