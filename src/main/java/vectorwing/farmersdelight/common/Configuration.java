package vectorwing.farmersdelight.common;

import com.google.common.collect.ImmutableList;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/**
 * Fabric replacement for the NeoForge config specs (COMMON and CLIENT). Values are plain holders with the upstream
 * defaults; {@link ConfigLoader} reads/writes {@code config/farmersdelight-common.json} and
 * {@code config/farmersdelight-client.json}. Read values with {@code Configuration.X.get()}.
 */
public class Configuration
{
	public static final String CATEGORY_SETTINGS = "settings";
	public static final String CATEGORY_FARMING = "farming";
	public static final String CATEGORY_CRAFTING = "crafting";
	public static final String CATEGORY_OVERRIDES = "overrides";
	public static final String CATEGORY_OVERRIDES_STACK_SIZE = "stack_size";
	public static final String CATEGORY_WORLD = "world";
	public static final String CATEGORY_DEBUG = "debug";
	/** Client values have no category upstream; they are stored at the top level of the client file. */
	public static final String CATEGORY_CLIENT = "";

	public enum Side { COMMON, CLIENT }

	private static final List<Value<?>> VALUES = new ArrayList<>();
	/** Every config value, in declaration order. */
	public static final List<Value<?>> ALL = Collections.unmodifiableList(VALUES);

	/** A config value with a default; replaced at load time by {@link ConfigLoader}. */
	public static final class Value<T> implements Supplier<T>
	{
		public final String key;
		/** Category path, dot-separated for nested categories (e.g. {@code overrides.stack_size}); empty for top level. */
		public final String category;
		public final String comment;
		public final Side side;
		public final T defaultValue;
		public final @Nullable Double min;
		public final @Nullable Double max;
		private volatile T value;

		Value(Side side, String category, String key, T defaultValue, String comment, @Nullable Double min, @Nullable Double max) {
			this.side = side;
			this.category = category;
			this.key = key;
			this.defaultValue = defaultValue;
			this.value = defaultValue;
			this.comment = comment;
			this.min = min;
			this.max = max;
			VALUES.add(this);
		}

		@Override
		public T get() {
			return value;
		}

		public void set(T value) {
			this.value = value;
		}
	}

	private static <T> Value<T> common(String category, String key, T def, String comment) {
		return new Value<>(Side.COMMON, category, key, def, comment, null, null);
	}

	private static Value<Double> commonRange(String category, String key, double def, double min, double max, String comment) {
		return new Value<>(Side.COMMON, category, key, def, comment, min, max);
	}

	private static <T> Value<T> client(String key, T def, String comment) {
		return new Value<>(Side.CLIENT, CATEGORY_CLIENT, key, def, comment, null, null);
	}

	// COMMON: settings
	public static final Value<Boolean> ENABLE_FARMERS_BUY_FD_CROPS = common(CATEGORY_SETTINGS, "enableFarmerFDTrades", true,
			"If enabled, Novice and Apprentice Farmer villagers will have a chance to buy crops from this mod.");
	public static final Value<Boolean> ENABLE_WANDERING_TRADER_SELLS_FD_ITEMS = common(CATEGORY_SETTINGS, "enableWanderingTraderFDTrades", true,
			"If enabled, the Wandering Trader will have a chance to sell seeds and plantables from this mod.");
	public static final Value<Boolean> ENABLE_ROPE_REELING = common(CATEGORY_SETTINGS, "enableRopeReeling", true,
			"If enabled, players will be able to reel back rope, bottom to top, when sneak-using with an empty hand on them.");
	public static final Value<List<String>> CANVAS_SIGN_DARK_BACKGROUND_LIST = common(CATEGORY_SETTINGS, "canvasSignDarkBackgroundList", ImmutableList.of("gray", "purple", "blue", "brown", "green", "red", "black"),
			"A list of dye colors that, when used as the background color of a Canvas Sign, should default to white text when placed. Dyes: [\"white\", \"orange\", \"magenta\", \"light_blue\", \"yellow\", \"lime\", \"pink\", \"gray\", \"light_gray\", \"cyan\", \"purple\", \"blue\", \"brown\", \"green\", \"red\", \"black\"]");

	// COMMON: farming
	public static final Value<Double> RICH_SOIL_BOOST_CHANCE = commonRange(CATEGORY_FARMING, "richSoilBoostChance", 0.2, 0.0, 1.0,
			"The chance (in decimal percentage) of Rich Soil providing a bone meal boost to a crop planted on it. Set to 0.0 to disable.");
	public static final Value<Boolean> ENABLE_TOMATO_VINE_CLIMBING_TAGGED_ROPES = common(CATEGORY_FARMING, "enableTomatoVineClimbingTaggedRopes", true,
			"If enabled, tomato crops will be able to climb any rope tagged as farmersdelight:ropes. If disabled, this will be restricted to this mod's rope only. Beware: this will convert these blocks into the block specified in defaultTomatoVineRope.");
	public static final Value<String> DEFAULT_TOMATO_VINE_ROPE = common(CATEGORY_FARMING, "defaultTomatoVineRope", "farmersdelight:rope",
			"Which rope should Tomato Vines leave behind when broken?");

	// COMMON: crafting
	public static final Value<Boolean> ENABLE_COOKING_POT_RECIPE_BOOK = common(CATEGORY_CRAFTING, "enableCookingPotRecipeBook", true,
			"If enabled, the Cooking Pot will provide a Recipe Book on its interface, similar to the one on Crafting Tables and Furnaces.");
	public static final Value<Boolean> ENABLE_VANILLA_CROP_CRATES = common(CATEGORY_CRAFTING, "enableVanillaCropCrates", true,
			"If enabled, storage crates (3x3) for vanilla crops (similar to Quark and Thermal Cultivation) will become craftable.");
	public static final Value<Double> CUTTING_BOARD_FORTUNE_BONUS = commonRange(CATEGORY_CRAFTING, "cuttingBoardFortuneBonus", 0.1, 0.0, 1.0,
			"How much (in decimal percentage) should each level of Fortune increase the odds of obtaining rare results on the Cutting Board? Set to 0.0 to disable.");

	// COMMON: overrides
	public static final Value<Boolean> ENABLE_VANILLA_SOUP_EXTRA_EFFECTS = common(CATEGORY_OVERRIDES, "enableVanillaSoupExtraEffects", true,
			"If enabled, soups and stews from Minecraft will grant Nourishment when eaten, similar to meals from this mod.");
	public static final Value<Boolean> ENABLE_RABBIT_STEW_BUFF = common(CATEGORY_OVERRIDES, "enableRabbitStewBuff", true,
			"If enabled, Rabbit Stew will be given improved food stats, to match its crafting cost.");
	public static final Value<Boolean> ENABLE_PUMPKIN_PIE_SNEAK_TO_PLACE = common(CATEGORY_OVERRIDES, "enablePumpkinPieSneakToPlace", false,
			"If enabled, Pumpkin Pie will require the user to sneak to place it down as a block.");
	public static final Value<Boolean> ENABLE_DISPENSER_TOOLS_CUTTING_BOARD = common(CATEGORY_OVERRIDES, "enableCuttingBoardDispenserBehavior", true,
			"If enabled, the Dispenser will be able to operate a Cutting Board in front of itself, using stored items as cutting tools.");

	// COMMON: overrides.stack_size
	public static final Value<Boolean> ENABLE_STACKABLE_SOUP_ITEMS = common(CATEGORY_OVERRIDES + "." + CATEGORY_OVERRIDES_STACK_SIZE, "enableStackableSoupItems", true,
			"If enabled, any item in the following list will become stackable to 16, much like Farmer's Delight's meals.");
	public static final Value<List<String>> SOUP_ITEM_LIST = common(CATEGORY_OVERRIDES + "." + CATEGORY_OVERRIDES_STACK_SIZE, "soupItemList", ImmutableList.of("minecraft:mushroom_stew", "minecraft:beetroot_soup", "minecraft:rabbit_stew"),
			"List of targeted food items. Defaults to vanilla soups and stews.");

	// COMMON: world
	public static final Value<Boolean> GENERATE_FD_CHEST_LOOT = common(CATEGORY_WORLD, "generateFDChestLoot", true,
			"If enabled, new loot pools will be added to chest loot across the game, containing items from this mod (ropes, crops, tools etc).");
	public static final Value<Boolean> GENERATE_VILLAGE_COMPOST_HEAPS = common(CATEGORY_WORLD, "generateVillageCompostHeaps", true,
			"If enabled, Compost Heaps (structures containing Organic Compost piles) will sometimes generate across Villages.");
	public static final Value<Boolean> GENERATE_VILLAGE_FARM_FD_CROPS = common(CATEGORY_WORLD, "generateFDCropsOnVillageFarms", true,
			"If enabled, crops from Farmer's Delight will sometimes replace standard crops in village farm plots.");

	// COMMON: debug
	public static final Value<Boolean> ENABLE_TOMATO_ROPE_PERMANENCE = common(CATEGORY_DEBUG, "enableTomatoRopePermanence", true,
			"Tomato crops hanging on rope will force-place a Rope block when broken. Due to technical limitations, this affects things such as commands, making them fail to 'setblock' at first. Disable this if this block is preventing you from editing a region in creative or with commands. For normal gameplay, I recommend leaving this enabled.");

	// CLIENT
	public static final Value<Boolean> ENABLE_NOURISHMENT_HUNGER_OVERLAY = client("enableNourishmentHungerOverlay", true,
			"If enabled, a gilded overlay will be shown over the food meter when the player has the Nourishment effect.");
	public static final Value<Boolean> ENABLE_COMFORT_HEALTH_OVERLAY = client("enableComfortHealthOverlay", true,
			"If enabled, a scrolling overlay will be shown over the health meter when the player has the Comfort effect.");
	public static final Value<Boolean> ENABLE_FOOD_EFFECT_TOOLTIP = client("enableFoodEffectTooltip", true,
			"If enabled, food items will display tooltips showing which effects they grant when eaten, if any. Applies to foods from both Minecraft and this mod.");
}
