package lumien.custommainmenu.config;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import lumien.custommainmenu.CustomMainMenu;
import lumien.custommainmenu.loader.LoaderHooks;

/** On/off switches shown on the config screen, stored in config/custommainmenu.json. */
public enum Options {
	ENABLED,
	CONFIG_BUTTON,
	BACKGROUND,
	PANORAMA,
	PANORAMA_ANIMATION,
	PANORAMA_BLUR,
	PANORAMA_GRADIENT,
	IMAGES,
	SPLASH_TEXT,
	LABELS,
	TOOLTIPS,
	SOUNDS,
	WEB_CONTENT,
	RELOAD_HOTKEY,
	TMCRASHES_BUTTON;

	private boolean value = true;

	public boolean get() {
		return value;
	}

	public void toggle() {
		value = !value;
	}

	public String key() {
		return name().toLowerCase(Locale.ROOT);
	}

	private static Path file() {
		return LoaderHooks.configDir().resolve("custommainmenu.json");
	}

	public static void load() {
		Path file = file();
		if (!Files.exists(file)) {
			save();
			return;
		}
		try {
			JsonObject json = new JsonParser().parse(new String(Files.readAllBytes(file), StandardCharsets.UTF_8)).getAsJsonObject();
			for (Options option : values()) {
				JsonElement element = json.get(option.key());
				if (element != null) option.value = element.getAsBoolean();
			}
		} catch (Exception e) {
			CustomMainMenu.LOG.error("Could not read {}", file, e);
		}
	}

	public static void save() {
		JsonObject json = new JsonObject();
		for (Options option : values()) json.addProperty(option.key(), option.value);
		try {
			Files.createDirectories(file().getParent());
			Files.write(file(), new GsonBuilder().setPrettyPrinting().create().toJson(json).getBytes(StandardCharsets.UTF_8));
		} catch (Exception e) {
			CustomMainMenu.LOG.error("Could not save {}", file(), e);
		}
	}
}
