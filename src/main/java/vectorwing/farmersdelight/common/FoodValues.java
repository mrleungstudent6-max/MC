package vectorwing.farmersdelight.common;

import com.google.common.collect.ImmutableMap;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import vectorwing.farmersdelight.common.registry.ModEffects;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class FoodValues
{
	public static final int BRIEF_DURATION = 600;    // 30 seconds
	public static final int SHORT_DURATION = 1200;    // 1 minute
	public static final int MEDIUM_DURATION = 3600;    // 3 minutes
	public static final int LONG_DURATION = 6000;    // 5 minutes

	/**
	 * In 26.4, food is split into FoodProperties (nutrition) and Consumable (animation, speed, effects on consume).
	 */
	public record FoodDef(FoodProperties food, Consumable consumable)
	{
		public Item.Properties apply(Item.Properties properties) {
			return properties.food(food, consumable);
		}

		public static class Builder
		{
			private int nutrition;
			private float saturationModifier;
			private boolean alwaysEdible;
			private boolean fast;
			private boolean drink;
			private final List<ApplyStatusEffectsConsumeEffect> effects = new ArrayList<>();

			public Builder nutrition(int nutrition) {
				this.nutrition = nutrition;
				return this;
			}

			public Builder saturationModifier(float saturationModifier) {
				this.saturationModifier = saturationModifier;
				return this;
			}

			public Builder alwaysEdible() {
				this.alwaysEdible = true;
				return this;
			}

			public Builder fast() {
				this.fast = true;
				return this;
			}

			public Builder drink() {
				this.drink = true;
				return this;
			}

			public Builder effect(Supplier<MobEffectInstance> effect, float probability) {
				this.effects.add(new ApplyStatusEffectsConsumeEffect(effect.get(), probability));
				return this;
			}

			public FoodDef build() {
				FoodProperties.Builder food = new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturationModifier);
				if (alwaysEdible) food.alwaysEdible();
				Consumable.Builder consumable = Consumable.builder().consumeSeconds(fast ? 0.8F : 1.6F);
				if (drink) consumable.animation(ItemUseAnimation.DRINK).sound(SoundEvents.GENERIC_DRINK);
				effects.forEach(consumable::onConsume);
				return new FoodDef(food.build(), consumable.build());
			}
		}
	}

	public static MobEffectInstance nourishment(int duration) {
		return new MobEffectInstance(ModEffects.NOURISHMENT, duration, 0, false, false);
	}

	// Raw Crops
	public static final FoodDef CABBAGE = (new FoodDef.Builder())
			.nutrition(2).saturationModifier(0.4f).build();
	public static final FoodDef TOMATO = (new FoodDef.Builder())
			.nutrition(1).saturationModifier(0.3f).build();
	public static final FoodDef ONION = (new FoodDef.Builder())
			.nutrition(2).saturationModifier(0.4f).build();

	// Drinks (mostly for effects)
	public static final FoodDef APPLE_CIDER = (new FoodDef.Builder())
			.drink().alwaysEdible().effect(() -> new MobEffectInstance(MobEffects.ABSORPTION, 1200, 0), 1.0F).build();

	// Basic Foods
	public static final FoodDef FRIED_EGG = (new FoodDef.Builder())
			.nutrition(4).saturationModifier(0.4f).build();
	public static final FoodDef TOMATO_SAUCE = (new FoodDef.Builder())
			.nutrition(4).saturationModifier(0.4f).build();
	public static final FoodDef WHEAT_DOUGH = (new FoodDef.Builder())
			.nutrition(2).saturationModifier(0.3f).effect(() -> new MobEffectInstance(MobEffects.HUNGER, 600, 0), 0.3F).build();
	public static final FoodDef RAW_PASTA = (new FoodDef.Builder())
			.nutrition(2).saturationModifier(0.3F).effect(() -> new MobEffectInstance(MobEffects.HUNGER, 600, 0), 0.3F).build();
	public static final FoodDef PIE_CRUST = (new FoodDef.Builder())
			.nutrition(2).saturationModifier(0.2f).build();
	public static final FoodDef PUMPKIN_SLICE = (new FoodDef.Builder())
			.nutrition(3).saturationModifier(0.3f).build();
	public static final FoodDef CABBAGE_LEAF = (new FoodDef.Builder())
			.nutrition(1).saturationModifier(0.4f).fast().build();
	public static final FoodDef MINCED_BEEF = (new FoodDef.Builder())
			.nutrition(2).saturationModifier(0.3f).fast().build();
	public static final FoodDef BEEF_PATTY = (new FoodDef.Builder())
			.nutrition(4).saturationModifier(0.8f).fast().build();
	public static final FoodDef CHICKEN_CUTS = (new FoodDef.Builder())
			.nutrition(1).saturationModifier(0.3f).effect(() -> new MobEffectInstance(MobEffects.HUNGER, 600, 0), 0.3F).fast().build();
	public static final FoodDef COOKED_CHICKEN_CUTS = (new FoodDef.Builder())
			.nutrition(3).saturationModifier(0.6f).fast().build();
	public static final FoodDef BACON = (new FoodDef.Builder())
			.nutrition(2).saturationModifier(0.3f).fast().build();
	public static final FoodDef COOKED_BACON = (new FoodDef.Builder())
			.nutrition(4).saturationModifier(0.8f).fast().build();
	public static final FoodDef COD_SLICE = (new FoodDef.Builder())
			.nutrition(1).saturationModifier(0.1f).fast().build();
	public static final FoodDef COOKED_COD_SLICE = (new FoodDef.Builder())
			.nutrition(3).saturationModifier(0.5f).fast().build();
	public static final FoodDef SALMON_SLICE = (new FoodDef.Builder())
			.nutrition(1).saturationModifier(0.1f).fast().build();
	public static final FoodDef COOKED_SALMON_SLICE = (new FoodDef.Builder())
			.nutrition(3).saturationModifier(0.8f).fast().build();
	public static final FoodDef MUTTON_CHOPS = (new FoodDef.Builder())
			.nutrition(1).saturationModifier(0.3f).fast().build();
	public static final FoodDef COOKED_MUTTON_CHOPS = (new FoodDef.Builder())
			.nutrition(3).saturationModifier(0.8f).fast().build();
	public static final FoodDef HAM = (new FoodDef.Builder())
			.nutrition(5).saturationModifier(0.3f).build();
	public static final FoodDef SMOKED_HAM = (new FoodDef.Builder())
			.nutrition(10).saturationModifier(0.8f).build();

	// Sweets
	public static final FoodDef POPSICLE = (new FoodDef.Builder())
			.nutrition(3).saturationModifier(0.2f).fast().alwaysEdible().build();
	public static final FoodDef COOKIES = (new FoodDef.Builder())
			.nutrition(2).saturationModifier(0.1f).fast().build();
	public static final FoodDef CAKE_SLICE = (new FoodDef.Builder())
			.nutrition(2).saturationModifier(0.1f).fast()
			.effect(() -> new MobEffectInstance(MobEffects.SPEED, 400, 0, false, false), 1.0F).build();
	public static final FoodDef PIE_SLICE = (new FoodDef.Builder())
			.nutrition(3).saturationModifier(0.3f).fast()
			.effect(() -> new MobEffectInstance(MobEffects.SPEED, 600, 0, false, false), 1.0F).build();
	public static final FoodDef FRUIT_SALAD = (new FoodDef.Builder())
			.nutrition(6).saturationModifier(0.6f)
			.effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 100, 0), 1.0F).build();
	public static final FoodDef GLOW_BERRY_CUSTARD = (new FoodDef.Builder())
			.nutrition(7).saturationModifier(0.6f).alwaysEdible()
			.effect(() -> new MobEffectInstance(MobEffects.GLOWING, 100, 0), 1.0F).build();

	// Handheld Foods
	public static final FoodDef MIXED_SALAD = (new FoodDef.Builder())
			.nutrition(6).saturationModifier(0.6f)
			.effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 100, 0), 1.0F).build();
	public static final FoodDef NETHER_SALAD = (new FoodDef.Builder())
			.nutrition(5).saturationModifier(0.4f)
			.effect(() -> new MobEffectInstance(MobEffects.NAUSEA, 240, 0), 0.3F).build();
	public static final FoodDef BARBECUE_STICK = (new FoodDef.Builder())
			.nutrition(8).saturationModifier(0.9f).build();
	public static final FoodDef EGG_SANDWICH = (new FoodDef.Builder())
			.nutrition(8).saturationModifier(0.8f).build();
	public static final FoodDef CHICKEN_SANDWICH = (new FoodDef.Builder())
			.nutrition(10).saturationModifier(0.8f).build();
	public static final FoodDef HAMBURGER = (new FoodDef.Builder())
			.nutrition(11).saturationModifier(0.8f).build();
	public static final FoodDef BACON_SANDWICH = (new FoodDef.Builder())
			.nutrition(10).saturationModifier(0.8f).build();
	public static final FoodDef MUTTON_WRAP = (new FoodDef.Builder())
			.nutrition(10).saturationModifier(0.8f).build();
	public static final FoodDef DUMPLINGS = (new FoodDef.Builder())
			.nutrition(8).saturationModifier(0.8f).build();
	public static final FoodDef STUFFED_POTATO = (new FoodDef.Builder())
			.nutrition(10).saturationModifier(0.7f).build();
	public static final FoodDef CABBAGE_ROLLS = (new FoodDef.Builder())
			.nutrition(5).saturationModifier(0.5f).build();
	public static final FoodDef SALMON_ROLL = (new FoodDef.Builder())
			.nutrition(7).saturationModifier(0.6f).build();
	public static final FoodDef COD_ROLL = (new FoodDef.Builder())
			.nutrition(7).saturationModifier(0.6f).build();
	public static final FoodDef KELP_ROLL = new FoodDef(new FoodProperties(12, 12, false), Consumable.builder().consumeSeconds(2.4f).build());
	public static final FoodDef KELP_ROLL_SLICE = (new FoodDef.Builder())
			.nutrition(6).saturationModifier(0.5f).fast().build();

	// Bowl Foods
	public static final FoodDef COOKED_RICE = (new FoodDef.Builder())
			.nutrition(6).saturationModifier(0.4f)
			.effect(() -> nourishment(BRIEF_DURATION), 1.0F).build();
	public static final FoodDef BONE_BROTH = (new FoodDef.Builder())
			.drink().nutrition(8).saturationModifier(0.7f)
			.effect(() -> nourishment(SHORT_DURATION), 1.0F).build();
	public static final FoodDef BEEF_STEW = (new FoodDef.Builder())
			.nutrition(12).saturationModifier(0.8f)
			.effect(() -> nourishment(MEDIUM_DURATION), 1.0F).build();
	public static final FoodDef VEGETABLE_SOUP = (new FoodDef.Builder())
			.nutrition(12).saturationModifier(0.8f)
			.effect(() -> nourishment(MEDIUM_DURATION), 1.0F).build();
	public static final FoodDef FISH_STEW = (new FoodDef.Builder())
			.nutrition(12).saturationModifier(0.8f)
			.effect(() -> nourishment(MEDIUM_DURATION), 1.0F).build();
	public static final FoodDef ONION_SOUP = (new FoodDef.Builder())
			.nutrition(12).saturationModifier(0.8f)
			.effect(() -> nourishment(MEDIUM_DURATION), 1.0F).build();
	public static final FoodDef CHICKEN_SOUP = (new FoodDef.Builder())
			.nutrition(12).saturationModifier(0.8f)
			.effect(() -> nourishment(MEDIUM_DURATION), 1.0F).build();
	public static final FoodDef FRIED_RICE = (new FoodDef.Builder())
			.nutrition(12).saturationModifier(0.8f)
			.effect(() -> nourishment(MEDIUM_DURATION), 1.0F).build();
	public static final FoodDef PUMPKIN_SOUP = (new FoodDef.Builder())
			.nutrition(14).saturationModifier(0.75f)
			.effect(() -> nourishment(LONG_DURATION), 1.0F).build();
	public static final FoodDef BAKED_COD_STEW = (new FoodDef.Builder())
			.nutrition(14).saturationModifier(0.75f)
			.effect(() -> nourishment(LONG_DURATION), 1.0F).build();
	public static final FoodDef NOODLE_SOUP = (new FoodDef.Builder())
			.nutrition(14).saturationModifier(0.75f)
			.effect(() -> nourishment(LONG_DURATION), 1.0F).build();

	// Plated Foods
	public static final FoodDef BACON_AND_EGGS = (new FoodDef.Builder())
			.nutrition(10).saturationModifier(0.6f)
			.effect(() -> nourishment(SHORT_DURATION), 1.0F).build();
	public static final FoodDef RATATOUILLE = (new FoodDef.Builder())
			.nutrition(10).saturationModifier(0.6f)
			.effect(() -> nourishment(SHORT_DURATION), 1.0F).build();
	public static final FoodDef STEAK_AND_POTATOES = (new FoodDef.Builder())
			.nutrition(12).saturationModifier(0.8f)
			.effect(() -> nourishment(MEDIUM_DURATION), 1.0F).build();
	public static final FoodDef PASTA_WITH_MEATBALLS = (new FoodDef.Builder())
			.nutrition(12).saturationModifier(0.8f)
			.effect(() -> nourishment(MEDIUM_DURATION), 1.0F).build();
	public static final FoodDef PASTA_WITH_MUTTON_CHOP = (new FoodDef.Builder())
			.nutrition(12).saturationModifier(0.8f)
			.effect(() -> nourishment(MEDIUM_DURATION), 1.0F).build();
	public static final FoodDef MUSHROOM_RICE = (new FoodDef.Builder())
			.nutrition(12).saturationModifier(0.8f)
			.effect(() -> nourishment(MEDIUM_DURATION), 1.0F).build();
	public static final FoodDef ROASTED_MUTTON_CHOPS = (new FoodDef.Builder())
			.nutrition(14).saturationModifier(0.75f)
			.effect(() -> nourishment(LONG_DURATION), 1.0F).build();
	public static final FoodDef VEGETABLE_NOODLES = (new FoodDef.Builder())
			.nutrition(14).saturationModifier(0.75f)
			.effect(() -> nourishment(LONG_DURATION), 1.0F).build();
	public static final FoodDef SQUID_INK_PASTA = (new FoodDef.Builder())
			.nutrition(14).saturationModifier(0.75f)
			.effect(() -> nourishment(LONG_DURATION), 1.0F).build();
	public static final FoodDef GRILLED_SALMON = (new FoodDef.Builder())
			.nutrition(14).saturationModifier(0.75f)
			.effect(() -> nourishment(MEDIUM_DURATION), 1.0F).build();

	// Feast Portions
	public static final FoodDef ROAST_CHICKEN = (new FoodDef.Builder())
			.nutrition(14).saturationModifier(0.75f)
			.effect(() -> nourishment(LONG_DURATION), 1.0F).build();
	public static final FoodDef STUFFED_PUMPKIN = (new FoodDef.Builder())
			.nutrition(14).saturationModifier(0.75f)
			.effect(() -> nourishment(LONG_DURATION), 1.0F).build();
	public static final FoodDef HONEY_GLAZED_HAM = (new FoodDef.Builder())
			.nutrition(14).saturationModifier(0.75f)
			.effect(() -> nourishment(LONG_DURATION), 1.0F).build();
	public static final FoodDef SHEPHERDS_PIE = (new FoodDef.Builder())
			.nutrition(14).saturationModifier(0.75f)
			.effect(() -> nourishment(LONG_DURATION), 1.0F).build();
	public static final FoodDef GLEAMING_SALAD = (new FoodDef.Builder())
			.nutrition(14).saturationModifier(0.75f)
			.effect(() -> nourishment(LONG_DURATION), 1.0F).build();

	public static final FoodDef DOG_FOOD = (new FoodDef.Builder())
			.nutrition(4).saturationModifier(0.2f).build();

	// Vanilla SoupItems
	public static final Map<Item, FoodDef> VANILLA_SOUP_EFFECTS = (new ImmutableMap.Builder<Item, FoodDef>())
			.put(Items.MUSHROOM_STEW, (new FoodDef.Builder())
					.effect(() -> nourishment(MEDIUM_DURATION), 1.0F).build())
			.put(Items.BEETROOT_SOUP, (new FoodDef.Builder())
					.effect(() -> nourishment(MEDIUM_DURATION), 1.0F).build())
			.put(Items.RABBIT_STEW, (new FoodDef.Builder())
					.effect(() -> nourishment(LONG_DURATION), 1.0F).build())
			.build();

	public static final FoodDef RABBIT_STEW_BUFF = (new FoodDef.Builder())
			.nutrition(14).saturationModifier(0.75f).effect(() -> nourishment(LONG_DURATION), 1.0F).build(); // use remainder (bowl) is set where the item components are modified
}
