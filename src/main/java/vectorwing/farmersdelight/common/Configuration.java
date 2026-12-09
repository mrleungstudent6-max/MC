package vectorwing.farmersdelight.common;

import com.google.common.collect.ImmutableList;

import java.util.List;
import java.util.function.Supplier;

/** Fabric replacement for the NeoForge config spec: plain values with upstream defaults (file-backed config TBD). */
public class Configuration
{
	public static final String CATEGORY_SETTINGS = "settings";
	public static final String CATEGORY_FARMING = "farming";
	public static final String CATEGORY_CRAFTING = "crafting";
	public static final String CATEGORY_OVERRIDES = "overrides";
	public static final String CATEGORY_OVERRIDES_STACK_SIZE = "stack_size";
	public static final String CATEGORY_WORLD = "world";
	public static final String CATEGORY_DEBUG = "debug";

	/** A config value with a default; replaceable at runtime by the (future) config loader. */
	public static final class Value<T> implements Supplier<T>
	{
		public final String key;
		private T value;
		Value(String key, T value) { this.key = key; this.value = value; }
		@Override public T get() { return value; }
		public void set(T value) { this.value = value; }
	}

	public static final Value<Boolean> ENABLE_FARMERS_BUY_FD_CROPS = new Value<>("enableFarmerFDTrades", true);
	public static final Value<Boolean> ENABLE_WANDERING_TRADER_SELLS_FD_ITEMS = new Value<>("enableWanderingTraderFDTrades", true);
	public static final Value<Boolean> ENABLE_ROPE_REELING = new Value<>("enableRopeReeling", true);
	public static final Value<List<String>> CANVAS_SIGN_DARK_BACKGROUND_LIST = new Value<>("canvasSignDarkBackgroundList", ImmutableList.of("gray", "purple", "blue", "brown", "green", "red", "black"));
	public static final Value<Double> RICH_SOIL_BOOST_CHANCE = new Value<>("richSoilBoostChance", 0.2);
	public static final Value<Boolean> ENABLE_TOMATO_VINE_CLIMBING_TAGGED_ROPES = new Value<>("enableTomatoVineClimbingTaggedRopes", true);
	public static final Value<String> DEFAULT_TOMATO_VINE_ROPE = new Value<>("defaultTomatoVineRope", "farmersdelight:rope");
	public static final Value<Boolean> ENABLE_COOKING_POT_RECIPE_BOOK = new Value<>("enableCookingPotRecipeBook", true);
	public static final Value<Boolean> ENABLE_VANILLA_CROP_CRATES = new Value<>("enableVanillaCropCrates", true);
	public static final Value<Double> CUTTING_BOARD_FORTUNE_BONUS = new Value<>("cuttingBoardFortuneBonus", 0.1);
	public static final Value<Boolean> ENABLE_VANILLA_SOUP_EXTRA_EFFECTS = new Value<>("enableVanillaSoupExtraEffects", true);
	public static final Value<Boolean> ENABLE_RABBIT_STEW_BUFF = new Value<>("enableRabbitStewBuff", true);
	public static final Value<Boolean> ENABLE_PUMPKIN_PIE_SNEAK_TO_PLACE = new Value<>("enablePumpkinPieSneakToPlace", false);
	public static final Value<Boolean> ENABLE_DISPENSER_TOOLS_CUTTING_BOARD = new Value<>("enableCuttingBoardDispenserBehavior", true);
	public static final Value<Boolean> ENABLE_STACKABLE_SOUP_ITEMS = new Value<>("enableStackableSoupItems", true);
	public static final Value<List<String>> SOUP_ITEM_LIST = new Value<>("soupItemList", ImmutableList.of("minecraft:mushroom_stew", "minecraft:beetroot_soup", "minecraft:rabbit_stew"));
	public static final Value<Boolean> GENERATE_FD_CHEST_LOOT = new Value<>("generateFDChestLoot", true);
	public static final Value<Boolean> GENERATE_VILLAGE_COMPOST_HEAPS = new Value<>("generateVillageCompostHeaps", true);
	public static final Value<Boolean> GENERATE_VILLAGE_FARM_FD_CROPS = new Value<>("generateFDCropsOnVillageFarms", true);
	public static final Value<Boolean> ENABLE_TOMATO_ROPE_PERMANENCE = new Value<>("enableTomatoRopePermanence", true);
	public static final Value<Boolean> ENABLE_NOURISHMENT_HUNGER_OVERLAY = new Value<>("enableNourishmentHungerOverlay", true);
	public static final Value<Boolean> ENABLE_COMFORT_HEALTH_OVERLAY = new Value<>("enableComfortHealthOverlay", true);
	public static final Value<Boolean> ENABLE_FOOD_EFFECT_TOOLTIP = new Value<>("enableFoodEffectTooltip", true);
}
