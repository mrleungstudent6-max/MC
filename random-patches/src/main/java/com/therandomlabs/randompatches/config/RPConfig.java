package com.therandomlabs.randompatches.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.loader.LoaderHooks;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Stored in config/randompatches.json. Same options and defaults as the original mod (which used TOML). */
public final class RPConfig {
	/** Allowed values of a number. */
	@Retention(RetentionPolicy.RUNTIME)
	public @interface Range {
		double min();

		double max();
	}

	/** Only applied after a restart of the game. */
	@Retention(RetentionPolicy.RUNTIME)
	public @interface Restart {}

	public static final class ClientBugFixes {
		public boolean fixWaterInCauldronsRenderingAsOpaque = true;
		public boolean fixEndPortalsOnlyRenderingFromAbove = true;
		@Restart public boolean fixVillagerRobeTextures = true;
		@Restart public boolean fixInvisiblePlayerModel = true;
	}

	public static final class KeyBindings {
		@Restart public boolean secondarySprint = true;
		@Restart public boolean dismount = true;
		@Restart public boolean toggleNarrator = true;
		@Restart public boolean pause = true;
		@Restart public boolean toggleGUI = true;
		@Restart public boolean toggleDebugInfo = true;
		public boolean doubleTapSprintingWhileFlying = true;
	}

	public static final class Window {
		public boolean customTitle = true;
		public String title = "Minecraft ${mcversion}";
		public String titleWithActivity = "Minecraft ${mcversion} - ${activity}";
		public boolean customIcon = true;
		public String icon16 = "";
		public String icon32 = "";
		public String icon256 = "";
	}

	public static final class Client {
		@Restart public boolean optimizeBambooRendering = true;
		public boolean removeGlowingEffectFromPotions = true;
		public boolean removeGlowingEffectFromEnchantedBooks = false;
		public boolean disableExperimentalSettingsWarning = true;
		@Restart @Range(min = 1, max = 260) public int framerateLimitSliderStepSize = 1;
		public boolean returnToMainMenuAfterDisconnect = false;
		public boolean contributorCapes = true;
	}

	public static final class ConnectionTimeouts {
		@Range(min = 1, max = Integer.MAX_VALUE) public int readTimeoutSeconds = 120;
		@Range(min = 1, max = Integer.MAX_VALUE) public int loginTimeoutTicks = 2400;
		@Range(min = 1, max = Integer.MAX_VALUE) public int keepAlivePacketIntervalSeconds = 15;
		@Range(min = 1, max = Integer.MAX_VALUE) public int keepAliveTimeoutSeconds = 120;
	}

	public static final class PacketSizeLimits {
		@Range(min = 0x100, max = Integer.MAX_VALUE) public int maxCompressedPacketSize = 0x1000000;
		@Range(min = 0x100, max = Integer.MAX_VALUE) public int maxNBTCompoundTagPacketSize = 0x1000000;
		@Range(min = 0x100, max = Integer.MAX_VALUE) public int maxClientCustomPayloadPacketSize = 0x1000000;
	}

	public static final class PlayerSpeedLimits {
		@Range(min = 0, max = Float.MAX_VALUE) public float defaultMaxSpeed = 1000000;
		@Range(min = 0, max = Float.MAX_VALUE) public float maxElytraSpeed = 1000000;
		@Range(min = 0, max = Double.MAX_VALUE) public double maxVehicleSpeed = 1000000;
	}

	public static final class MiscBugFixes {
		public boolean fixMC2025 = true;
		public boolean fixAnimalBreedingHearts = true;
		public boolean fixEntitiesNotBeingConsideredWetInCauldrons = true;
		public boolean fixMobsNotCrossingRails = true;
		public boolean fixBoatFallDamage = true;
		public PlayerHeadStackingFixMode fixPlayerHeadStacking = PlayerHeadStackingFixMode.REQUIRE_SAME_PLAYER_AND_TEXTURE_URL;
		public boolean fixDuplicateEntityUUIDs = true;
		public boolean logFixedDuplicateEntityUUIDs = true;
		public boolean fixRecipeBookNotMovingIngredientsWithTags = true;
	}

	public static final class Misc {
		public double boatBuoyancyUnderFlowingWater = 0.023;
		/** -1 = never. */
		@Range(min = -1, max = Integer.MAX_VALUE) public int underwaterBoatPassengerEjectionDelayTicks = 60;
		/** Empty = no command. */
		public String configReloadCommand = "rpconfigreload";
		/** Dangerous: old worlds are not converted any more. */
		@Restart public boolean disableDataFixerUpper = false;
		/** Simple class names of mixins (with or without "Mixin") that are not applied. */
		@Restart public List<String> mixinBlacklist = new ArrayList<>();
	}

	public enum PlayerHeadStackingFixMode {
		DISABLED, REQUIRE_SAME_PLAYER_AND_TEXTURE_URL, REQUIRE_SAME_PLAYER
	}

	// The field names are the names of the sections in the file
	public ClientBugFixes clientBugFixes = new ClientBugFixes();
	public KeyBindings keyBindings = new KeyBindings();
	public Window window = new Window();
	public Client client = new Client();
	public ConnectionTimeouts connectionTimeouts = new ConnectionTimeouts();
	public PacketSizeLimits packetSizeLimits = new PacketSizeLimits();
	public PlayerSpeedLimits playerSpeedLimits = new PlayerSpeedLimits();
	public MiscBugFixes miscBugFixes = new MiscBugFixes();
	public Misc misc = new Misc();

	private static Gson gson() {
		return new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
	}

	private static Path file() {
		return LoaderHooks.configDir().resolve("randompatches.json");
	}

	public static RPConfig load() {
		RPConfig config = new RPConfig();
		Path file = file();
		if (Files.exists(file)) {
			try {
				JsonObject json = new JsonParser().parse(new String(Files.readAllBytes(file), StandardCharsets.UTF_8)).getAsJsonObject();
				RPConfig read = gson().fromJson(json, RPConfig.class);
				if (read != null) config = read;
			} catch (Exception e) {
				RandomPatches.logger.error("Could not read {}, using the defaults", file, e);
				config.validate();
				return config; // keep the broken file
			}
		}
		config.validate();
		config.save();
		return config;
	}

	/** Replaces nulls and values out of range. */
	public void validate() {
		RPConfig defaults = new RPConfig();
		try {
			for (java.lang.reflect.Field section : RPConfig.class.getFields()) {
				if (section.get(this) == null) section.set(this, section.get(defaults));
				for (java.lang.reflect.Field option : section.getType().getFields()) {
					Object value = option.get(section.get(this));
					if (value == null) option.set(section.get(this), option.get(section.get(defaults)));
					Range range = option.getAnnotation(Range.class);
					if (range == null) continue;
					double number = ((Number) value).doubleValue();
					if (!(number >= range.min() && number <= range.max())) option.set(section.get(this), option.get(section.get(defaults)));
				}
			}
		} catch (IllegalAccessException e) {
			throw new IllegalStateException(e);
		}
		misc.configReloadCommand = misc.configReloadCommand.trim();
		// The timeout has to be a multiple of the interval
		long interval = connectionTimeouts.keepAlivePacketIntervalSeconds;
		long timeout = (connectionTimeouts.keepAliveTimeoutSeconds + interval - 1) / interval * interval;
		connectionTimeouts.keepAliveTimeoutSeconds = (int) Math.min(timeout, Integer.MAX_VALUE);
	}

	public void save() {
		try {
			Files.createDirectories(file().getParent());
			Files.write(file(), gson().toJson(this).getBytes(StandardCharsets.UTF_8));
		} catch (Exception e) {
			RandomPatches.logger.error("Could not save {}", file(), e);
		}
	}

	/** Used by the mixin plugin. */
	public boolean isMixinEnabled(String className) {
		String name = className.substring(className.lastIndexOf('.') + 1);
		if (name.endsWith("Mixin")) name = name.substring(0, name.length() - 5);
		if (className.contains(".datafixerupper.") && !misc.disableDataFixerUpper) return false;
		return !misc.mixinBlacklist.contains(name) && !misc.mixinBlacklist.contains(name + "Mixin");
	}
}
