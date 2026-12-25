package lumien.custommainmenu.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import lumien.custommainmenu.CustomMainMenu;
import lumien.custommainmenu.content.Action;
import lumien.custommainmenu.content.TextSource;
import lumien.custommainmenu.content.Texture;

/** One menu file. The format is the one of the original mod (1.7 - 1.12). */
public final class MenuConfig {
	private static final Random RANDOM = new Random();

	public final List<Button> buttons = new ArrayList<>();
	public final List<Label> labels = new ArrayList<>();
	public final List<Image> images = new ArrayList<>();
	public SplashText splash;
	public Panorama panorama;
	public Background background;

	private final Map<String, Alignment> alignments = new HashMap<>();
	private final List<Texture> textures = new ArrayList<>();

	public MenuConfig(JsonObject json) {
		alignment("top_left", 0, 0);
		alignment("top_center", 0.5F, 0);
		alignment("top_right", 1, 0);
		alignment("left_center", 0, 0.5F);
		alignment("center", 0.5F, 0.5F);
		alignment("right_center", 1, 0.5F);
		alignment("bottom_left", 0, 1);
		alignment("bottom_center", 0.5F, 1);
		alignment("bottom_right", 1, 1);
		alignment("button", 0.5F, 0.25F);
		for (Map.Entry<String, JsonElement> entry : entries(json, "alignments")) {
			JsonObject object = entry.getValue().getAsJsonObject();
			alignment(entry.getKey(), object.get("factorWidth").getAsFloat(), object.get("factorHeight").getAsFloat());
		}
		for (Map.Entry<String, JsonElement> entry : entries(json, "buttons")) buttons.add(new Button(entry.getKey(), entry.getValue().getAsJsonObject()));
		if (json.has("texts")) CustomMainMenu.LOG.error("The \"texts\" category has been renamed to \"labels\".");
		for (Map.Entry<String, JsonElement> entry : entries(json, "labels")) labels.add(new Label(entry.getKey(), entry.getValue().getAsJsonObject()));
		for (Map.Entry<String, JsonElement> entry : entries(json, "images")) images.add(new Image(entry.getValue().getAsJsonObject()));
		if (json.has("other")) {
			JsonObject other = json.getAsJsonObject("other");
			if (other.has("splash-text")) splash = new SplashText(other.getAsJsonObject("splash-text"));
			if (other.has("panorama")) panorama = new Panorama(other.getAsJsonObject("panorama"));
			if (other.has("background")) background = new Background(other.get("background"));
		}
	}

	private void alignment(String name, float x, float y) {
		alignments.put(name, new Alignment(x, y));
	}

	private static Iterable<Map.Entry<String, JsonElement>> entries(JsonObject json, String category) {
		return json.has(category) ? json.getAsJsonObject(category).entrySet() : Collections.<Map.Entry<String, JsonElement>>emptySet();
	}

	private Alignment alignment(JsonObject json, String fallback) {
		if (!json.has("alignment")) return alignments.get(fallback);
		Alignment alignment = alignments.get(json.get("alignment").getAsString());
		return alignment != null ? alignment : alignments.get("top_left");
	}

	private Texture texture(String name) {
		Texture texture = Texture.of(name);
		textures.add(texture);
		return texture;
	}

	/** Frees the textures that were uploaded for this menu. */
	void close() {
		textures.forEach(Texture::close);
	}

	/** A string, or a random entry of an array. */
	static String string(JsonElement json) {
		if (json.isJsonArray()) {
			JsonArray array = json.getAsJsonArray();
			return array.get(RANDOM.nextInt(array.size())).getAsString();
		}
		return json.getAsString();
	}

	private static String string(JsonObject json, String key) {
		return json.has(key) ? string(json.get(key)) : null;
	}

	private static int integer(JsonObject json, String key, int fallback) {
		return json.has(key) ? json.get(key).getAsInt() : fallback;
	}

	private static boolean bool(JsonObject json, String key, boolean fallback) {
		return json.has(key) ? json.get(key).getAsBoolean() : fallback;
	}

	private static TextSource text(JsonObject json, String key, TextSource fallback) {
		return json.has(key) ? TextSource.of(json.get(key)) : fallback;
	}

	private static Action action(JsonObject json) {
		return json.has("action") ? Action.of(json.getAsJsonObject("action")) : null;
	}

	public static final class Alignment {
		private final float x;
		private final float y;

		Alignment(float x, float y) {
			this.x = x;
			this.y = y;
		}
	}

	public abstract static class Element {
		private final int posX;
		private final int posY;
		private final Alignment alignment;

		Element(JsonObject json, Alignment alignment) {
			this.posX = json.get("posX").getAsInt();
			this.posY = json.get("posY").getAsInt();
			this.alignment = alignment;
		}

		public int x(int screenWidth) {
			return (int) (posX + screenWidth * alignment.x);
		}

		public int y(int screenHeight) {
			return (int) (posY + screenHeight * alignment.y);
		}
	}

	public final class Button extends Element {
		public final String name;
		public final TextSource text;
		public final TextSource hoverText;
		public final TextSource tooltip;
		public final Action action;
		public final int width;
		public final int height;
		public final int imageWidth;
		public final int imageHeight;
		public final Texture texture;
		public final int normalTextColor;
		public final int hoverTextColor;
		public final boolean shadow;
		public final String pressSound;
		public final String hoverSound;
		public final int textOffsetX;
		public final int textOffsetY;
		/** The button of the normal title screen this one stands in for: an old button id or its text. */
		public final String wrapped;

		Button(String name, JsonObject json) {
			super(json, alignment(json, "button"));
			this.name = name;
			this.text = text(json, "text", TextSource.EMPTY);
			this.hoverText = text(json, "hoverText", text);
			this.tooltip = text(json, "tooltip", null);
			this.action = action(json);
			this.width = json.get("width").getAsInt();
			this.height = json.get("height").getAsInt();
			this.imageWidth = integer(json, "imageWidth", width);
			this.imageHeight = integer(json, "imageHeight", height);
			this.texture = json.has("texture") ? texture(string(json, "texture")) : null;
			this.normalTextColor = integer(json, "normalTextColor", 0xE0E0E0);
			this.hoverTextColor = integer(json, "hoverTextColor", 0xFFFFA0);
			this.shadow = bool(json, "shadow", true);
			this.pressSound = string(json, "pressSound");
			this.hoverSound = string(json, "hoverSound");
			this.textOffsetX = integer(json, "textOffsetX", 0);
			this.textOffsetY = integer(json, "textOffsetY", 0);
			String id = string(json, "wrappedButton");
			this.wrapped = "-1".equals(id) ? null : id;
		}
	}

	public enum Anchor { START, MIDDLE, END }

	public final class Label extends Element {
		public final String name;
		public final TextSource text;
		public final TextSource hoverText;
		public final int color;
		public final int hoverColor;
		public final Action action;
		public final float fontSize;
		public final String pressSound;
		public final String hoverSound;
		public final Anchor anchor;

		Label(String name, JsonObject json) {
			super(json, alignment(json, "top_left"));
			this.name = name;
			this.text = name.equals("fml") ? TextSource.LOADER_INFO : text(json, "text", TextSource.EMPTY);
			this.hoverText = name.equals("fml") ? text : text(json, "hoverText", text);
			this.color = integer(json, "color", -1);
			this.hoverColor = integer(json, "hoverColor", color);
			this.action = action(json);
			this.fontSize = json.has("fontSize") ? json.get("fontSize").getAsFloat() : 1;
			this.pressSound = string(json, "pressSound");
			this.hoverSound = string(json, "hoverSound");
			this.anchor = json.has("anchor") ? Anchor.valueOf(json.get("anchor").getAsString().toUpperCase(Locale.ROOT)) : Anchor.START;
		}
	}

	public final class Image extends Element {
		public final int width;
		public final int height;
		public final Texture image;
		public final Texture hoverImage;
		public final Slideshow slideshow;

		Image(JsonObject json) {
			super(json, alignment(json, "top_left"));
			this.width = json.get("width").getAsInt();
			this.height = json.get("height").getAsInt();
			this.image = json.has("image") ? texture(string(json, "image")) : null;
			this.hoverImage = json.has("hoverImage") ? texture(string(json, "hoverImage")) : null;
			this.slideshow = image == null && json.has("slideshow") ? new Slideshow(json.getAsJsonObject("slideshow")) : null;
			if (image == null && slideshow == null) throw new IllegalArgumentException("Images need an \"image\" or a \"slideshow\"");
		}
	}

	public final class Slideshow {
		private final List<Texture> images = new ArrayList<>();
		private final int displayDuration;
		private final int fadeDuration;
		private final long start = System.currentTimeMillis();

		Slideshow(JsonObject json) {
			for (JsonElement image : json.getAsJsonArray("images")) images.add(texture(image.getAsString()));
			if (images.isEmpty()) throw new IllegalArgumentException("A slideshow needs at least one image");
			displayDuration = Math.max(0, integer(json, "displayDuration", 60));
			fadeDuration = Math.max(1, integer(json, "fadeDuration", 20));
			if (bool(json, "shuffle", false)) Collections.shuffle(images);
		}

		/** Position in the slideshow; the whole part is the image, the rest the time it has been shown, in images. */
		private double progress() {
			return (System.currentTimeMillis() - start) / 50.0 / (displayDuration + fadeDuration);
		}

		public Texture current() {
			return images.get((int) (progress() % images.size()));
		}

		public Texture next() {
			return images.get((int) ((progress() + 1) % images.size()));
		}

		/** How far the next image has faded in, 0 to 1. */
		public float fade() {
			double ticks = progress() % 1 * (displayDuration + fadeDuration);
			return (float) Math.max(0, (ticks - displayDuration) / fadeDuration);
		}
	}

	public final class SplashText extends Element {
		public final TextSource texts;
		public final int color;
		public final boolean synced;
		private String chosen;

		SplashText(JsonObject json) {
			super(json, alignment(json, "top_center"));
			color = integer(json, "color", -256);
			synced = bool(json, "synced", false);
			texts = text(json, "texts", TextSource.file(json.has("file") ? string(json, "file") : "texts/splashes.txt"));
		}

		/** Picked once per menu; stays empty until the text file or web page is available. */
		public String current() {
			if (synced) {
				MenuConfig main = CustomMainMenu.menu(MenuConfigs.MAIN);
				if (main != null && main != MenuConfig.this && main.splash != null && !main.splash.synced) return main.splash.current();
			}
			if (chosen == null) {
				java.util.Calendar today = java.util.Calendar.getInstance();
				chosen = holiday(today.get(java.util.Calendar.MONTH) + 1, today.get(java.util.Calendar.DAY_OF_MONTH));
			}
			if (chosen == null) {
				List<String> lines = new ArrayList<>(Arrays.asList(texts.get().split("\n")));
				lines.removeIf(line -> line.trim().isEmpty());
				if (!lines.isEmpty()) chosen = lines.get(RANDOM.nextInt(lines.size())).trim();
			}
			return chosen == null ? "" : chosen;
		}

		private String holiday(int month, int day) {
			switch (month * 100 + day) {
				case 1109: return "Happy birthday, ez!";
				case 601: return "Happy birthday, Notch!";
				case 1224: return "Merry X-mas!";
				case 101: return "Happy new year!";
				case 1031: return "OOoooOOOoooo! Spooky!";
				default: return null;
			}
		}
	}

	public final class Panorama {
		public final Texture[] sides = new Texture[6];
		public final boolean blur;
		public final boolean gradient;
		private final boolean animate;
		private final boolean synced;
		private final int position;
		private final int animationSpeed;
		private final long start = System.currentTimeMillis();

		Panorama(JsonObject json) {
			String name = string(json, "images");
			for (int i = 0; i < sides.length; i++) sides[i] = texture(name.replace("%c", Integer.toString(i)));
			blur = bool(json, "blur", true);
			gradient = bool(json, "gradient", true);
			animate = bool(json, "animate", true);
			synced = bool(json, "synced", false);
			position = integer(json, "position", 0);
			animationSpeed = integer(json, "animationSpeed", 1);
		}

		/** Current position of the camera, in ticks at normal speed. */
		public float time() {
			if (synced) {
				MenuConfig main = CustomMainMenu.menu(MenuConfigs.MAIN);
				if (main != null && main != MenuConfig.this && main.panorama != null && !main.panorama.synced) return main.panorama.time();
			}
			if (!animate || !Options.PANORAMA_ANIMATION.get()) return position;
			return position + (System.currentTimeMillis() - start) / 50F * animationSpeed;
		}
	}

	public enum Mode { FILL, STRETCH, CENTER, TILE }

	public final class Background {
		/** Use the background of the options screens instead of an image. */
		public final boolean options;
		public final Texture image;
		public final Slideshow slideshow;
		public final Mode mode;
		private final boolean syncedSlideshow;

		Background(JsonElement element) {
			options = element.isJsonPrimitive() && element.getAsString().equals("options");
			JsonObject json = options ? new JsonObject() : element.getAsJsonObject();
			JsonObject slides = json.has("slideshow") ? json.getAsJsonObject("slideshow") : null;
			syncedSlideshow = slides != null && bool(slides, "synced", false);
			slideshow = slides != null && !syncedSlideshow ? new Slideshow(slides) : null;
			image = json.has("image") && slides == null ? texture(string(json, "image")) : null;
			mode = json.has("mode") ? Mode.valueOf(json.get("mode").getAsString().toUpperCase(Locale.ROOT)) : Mode.FILL;
			if (!options && image == null && slides == null) throw new IllegalArgumentException("The background needs an \"image\" or a \"slideshow\"");
		}

		public Slideshow slideshow() {
			if (!syncedSlideshow) return slideshow;
			MenuConfig main = CustomMainMenu.menu(MenuConfigs.MAIN);
			return main == null || main.background == null ? null : main.background.slideshow;
		}
	}
}
