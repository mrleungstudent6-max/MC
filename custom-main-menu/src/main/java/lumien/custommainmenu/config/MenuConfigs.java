package lumien.custommainmenu.config;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lumien.custommainmenu.compat.Compat;
import lumien.custommainmenu.loader.LoaderHooks;

/** All menus found in config/CustomMainMenu, including the variants for single GUI scales. */
public final class MenuConfigs {
	public static final String MAIN = "mainmenu";
	private static final String DEFAULT_FILE = "/assets/custommainmenu/mainmenu_default.json";
	/** File name suffixes; the index is the value of the GUI scale setting. */
	private static final String[] SCALES = {"_auto", "_small", "_normal", "_large"};

	private final Map<String, MenuConfig> menus = new HashMap<>();

	public static Path folder() {
		return LoaderHooks.configDir().resolve("CustomMainMenu");
	}

	public MenuConfig get(String name) {
		int scale = Compat.guiScale();
		MenuConfig scaled = scale >= 0 && scale < SCALES.length ? menus.get(name + SCALES[scale]) : null;
		return scaled != null ? scaled : menus.get(name);
	}

	public void load() throws IOException {
		Path folder = folder();
		Files.createDirectories(folder);
		Path main = folder.resolve(MAIN + ".json");
		if (!Files.exists(main)) {
			try (InputStream input = MenuConfigs.class.getResourceAsStream(DEFAULT_FILE)) {
				Files.copy(input, main);
			}
		}
		List<Path> files = new ArrayList<>();
		try (Stream<Path> stream = Files.list(folder)) {
			files.addAll(stream.filter(path -> path.toString().endsWith(".json")).sorted().collect(Collectors.toList()));
		}
		for (Path file : files) {
			String name = file.getFileName().toString();
			name = name.substring(0, name.length() - ".json".length());
			try {
				add(name, decode(Files.readAllBytes(file)));
			} catch (RuntimeException e) {
				throw new IOException("Invalid menu file " + file, e);
			}
		}
	}

	/** Used when the files are unusable on the first start. */
	public void loadBuiltIn() {
		try (InputStream input = MenuConfigs.class.getResourceAsStream(DEFAULT_FILE)) {
			java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
			byte[] buffer = new byte[4096];
			for (int read; (read = input.read(buffer)) > 0; ) bytes.write(buffer, 0, read);
			add(MAIN, decode(bytes.toByteArray()));
		} catch (IOException e) {
			throw new IllegalStateException(e);
		}
	}

	private void add(String name, String json) {
		menus.put(name, new MenuConfig(new JsonParser().parse(json).getAsJsonObject()));
	}

	/** Files written for the 1.12 version are often not UTF-8 because of the section sign. */
	private static String decode(byte[] bytes) {
		try {
			return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
		} catch (CharacterCodingException e) {
			return new String(bytes, StandardCharsets.ISO_8859_1);
		}
	}

	public void close() {
		menus.values().forEach(MenuConfig::close);
	}
}
