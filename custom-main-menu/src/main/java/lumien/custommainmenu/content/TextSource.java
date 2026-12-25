package lumien.custommainmenu.content;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import lumien.custommainmenu.CustomMainMenu;
import lumien.custommainmenu.compat.Compat;
import lumien.custommainmenu.config.Options;
import lumien.custommainmenu.loader.LoaderHooks;
import net.minecraft.locale.Language;
import net.minecraft.resources.Identifier;

/** Text of a menu element: a fixed text, a file of a resource pack or a web page. */
public interface TextSource {
	TextSource EMPTY = () -> "";
	TextSource LOADER_INFO = () -> "Minecraft " + Compat.minecraftVersion() + "\n" + LoaderHooks.loaderName() + " " + LoaderHooks.loaderVersion()
			+ "\n" + LoaderHooks.modCount() + " mods loaded";

	String get();

	/** The text as shown: translated, with the placeholders filled in. */
	default String display() {
		return format(get());
	}

	static String format(String text) {
		if (text.isEmpty()) return text;
		// Formatting codes in front of a translation key
		if (text.length() > 2 && text.charAt(0) == '\u00a7') return text.substring(0, 2) + format(text.substring(2));
		// Only Forge and NeoForge have this text
		if (text.equals("fml.menu.mods") && !LoaderHooks.isForgeLike()) text = "custommainmenu.mods";
		//#if mc < 12101
		// Not translatable yet
		if (text.equals("title.credits") && !Language.getInstance().has(text)) return "Copyright Mojang AB. Do not distribute!";
		//#endif
		return Placeholders.replace(Language.getInstance().getOrDefault(text));
	}

	static TextSource of(JsonElement json) {
		if (json.isJsonObject()) {
			JsonObject object = json.getAsJsonObject();
			String type = object.get("type").getAsString();
			if (type.equals("web")) return new Web(object.get("url").getAsString(), object.has("refreshInterval") ? object.get("refreshInterval").getAsInt() : -1);
			if (type.equals("file")) return file(object.get("location").getAsString());
			throw new IllegalArgumentException("Unknown text type " + type);
		}
		String text;
		if (json.isJsonArray()) {
			JsonArray array = json.getAsJsonArray();
			text = array.get(new Random().nextInt(array.size())).getAsString();
		} else text = json.getAsString();
		if (text.startsWith("web:")) return new Web(text.substring(4), -1);
		if (text.startsWith("file:")) return file(text.substring(5));
		return () -> text;
	}

	static TextSource file(String location) {
		return new ResourceFile(location);
	}

	static byte[] read(InputStream input) throws IOException {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		byte[] buffer = new byte[8192];
		for (int read; (read = input.read(buffer)) > 0; ) out.write(buffer, 0, read);
		return out.toByteArray();
	}

	static byte[] download(String url) throws IOException {
		URLConnection connection = new URL(url).openConnection();
		connection.setConnectTimeout(10000);
		connection.setReadTimeout(20000);
		try (InputStream input = connection.getInputStream()) {
			return read(input);
		}
	}

	final class ResourceFile implements TextSource {
		private static final long RETRY_MS = 1000;
		private final String location;
		private String text;
		private long nextTry;

		ResourceFile(String location) {
			this.location = location;
		}

		@Override
		public String get() {
			// The first menu opens before the resource packs are loaded, so keep trying
			if (text == null && System.currentTimeMillis() >= nextTry) {
				nextTry = System.currentTimeMillis() + RETRY_MS;
				Identifier id = Identifier.tryParse(location);
				if (id == null) {
					CustomMainMenu.LOG.error("Invalid file name {}", location);
					text = "";
				} else {
					try (InputStream input = Compat.openResource(id)) {
						text = new String(read(input), StandardCharsets.UTF_8).replace("\r", "");
					} catch (IOException e) {
						CustomMainMenu.LOG.debug("Text file {} is not available", location);
					}
				}
			}
			return text == null ? "" : text;
		}
	}

	final class Web implements TextSource {
		private static final int MIN_REFRESH_TICKS = 60;
		private final String url;
		private final int refreshTicks;
		private volatile String text = "";
		private volatile boolean loading;
		private long lastLoad;

		Web(String url, int refreshTicks) {
			this.url = url;
			this.refreshTicks = refreshTicks;
		}

		@Override
		public String get() {
			if (!Options.WEB_CONTENT.get()) return "";
			long now = System.currentTimeMillis();
			boolean due = lastLoad == 0 || refreshTicks >= MIN_REFRESH_TICKS && now - lastLoad >= refreshTicks * 50L;
			if (due && !loading) {
				loading = true;
				lastLoad = now;
				String address = Placeholders.replace(url);
				Thread thread = new Thread(() -> {
					try {
						text = new String(download(address), StandardCharsets.UTF_8).replace("\r", "").replaceAll("\n+$", "");
					} catch (Exception e) {
						CustomMainMenu.LOG.error("Could not load the text {}", address, e);
					} finally {
						loading = false;
					}
				}, "CustomMainMenu text");
				thread.setDaemon(true);
				thread.start();
			}
			return text;
		}
	}
}
