package vectorwing.farmersdelight.common.crafting.display;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;

import java.util.List;

/**
 * 26.4 recipe book display for cooking pot recipes (registered as {@code farmersdelight:cooking_pot} in the
 * {@code minecraft:recipe_display} registry). This is what the server sends to the client recipe book for every
 * unlocked {@link vectorwing.farmersdelight.common.crafting.CookingPotRecipe}: the client uses it to draw the recipe
 * button, the ghost ingredients (3x2 shapeless grid), the meal result and the serving container.
 */
public record CookingPotRecipeDisplay(List<SlotDisplay> ingredients, SlotDisplay container, SlotDisplay result, SlotDisplay craftingStation,
									  int cookingTime, float experience) implements RecipeDisplay
{
	public static final MapCodec<CookingPotRecipeDisplay> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			SlotDisplay.CODEC.listOf().fieldOf("ingredients").forGetter(CookingPotRecipeDisplay::ingredients),
			SlotDisplay.CODEC.fieldOf("container").forGetter(CookingPotRecipeDisplay::container),
			SlotDisplay.CODEC.fieldOf("result").forGetter(CookingPotRecipeDisplay::result),
			SlotDisplay.CODEC.fieldOf("crafting_station").forGetter(CookingPotRecipeDisplay::craftingStation),
			Codec.INT.fieldOf("cooking_time").forGetter(CookingPotRecipeDisplay::cookingTime),
			Codec.FLOAT.fieldOf("experience").forGetter(CookingPotRecipeDisplay::experience)
	).apply(i, CookingPotRecipeDisplay::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, CookingPotRecipeDisplay> STREAM_CODEC = StreamCodec.composite(
			SlotDisplay.STREAM_CODEC.apply(ByteBufCodecs.list()), CookingPotRecipeDisplay::ingredients,
			SlotDisplay.STREAM_CODEC, CookingPotRecipeDisplay::container,
			SlotDisplay.STREAM_CODEC, CookingPotRecipeDisplay::result,
			SlotDisplay.STREAM_CODEC, CookingPotRecipeDisplay::craftingStation,
			ByteBufCodecs.VAR_INT, CookingPotRecipeDisplay::cookingTime,
			ByteBufCodecs.FLOAT, CookingPotRecipeDisplay::experience,
			CookingPotRecipeDisplay::new
	);

	public static final RecipeDisplay.Type<CookingPotRecipeDisplay> TYPE = new RecipeDisplay.Type<>(MAP_CODEC, STREAM_CODEC);

	public CookingPotRecipeDisplay {
		ingredients = List.copyOf(ingredients);
	}

	@Override
	public RecipeDisplay.Type<CookingPotRecipeDisplay> type() {
		return TYPE;
	}

	@Override
	public boolean isEnabled(FeatureFlagSet enabledFeatures) {
		return this.ingredients.stream().allMatch(e -> e.isEnabled(enabledFeatures))
				&& this.container.isEnabled(enabledFeatures)
				&& RecipeDisplay.super.isEnabled(enabledFeatures);
	}
}
