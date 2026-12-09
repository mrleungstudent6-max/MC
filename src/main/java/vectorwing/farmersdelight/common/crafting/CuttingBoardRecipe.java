package vectorwing.farmersdelight.common.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import vectorwing.farmersdelight.common.crafting.ingredient.ChanceResult;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;
import vectorwing.farmersdelight.compat.items.RecipeWrapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * JSON (26.4):
 * <pre>
 * { "type": "farmersdelight:cutting", "group"?: "", "ingredients": [ingredient] (exactly one),
 *   "tool": ingredient (e.g. "#c:tools/knife"),
 *   "result": [ {"item": {"id": "..", "count"?: n}, "chance"?: f} x1..4 ],
 *   "sound"?: {"sound_id": "..", "range"?: f} or a sound event id }
 * </pre>
 */
public class CuttingBoardRecipe implements Recipe<CuttingBoardRecipeInput>
{
	public static final int MAX_RESULTS = 4;

	private static final Codec<Ingredient> SINGLE_INGREDIENT_LIST = Ingredient.CODEC.listOf().flatXmap(ingredients -> {
		if (ingredients.isEmpty()) {
			return DataResult.error(() -> "No ingredients for cutting recipe");
		}
		if (ingredients.size() > 1) {
			return DataResult.error(() -> "Too many ingredients for cutting recipe! Please define only one ingredient");
		}
		return DataResult.success(ingredients.getFirst());
	}, ingredient -> DataResult.success(List.of(ingredient)));

	private static final Codec<List<ChanceResult>> RESULTS_CODEC = ChanceResult.CODEC.listOf().flatXmap(results -> {
		if (results.isEmpty()) {
			return DataResult.error(() -> "No results for cutting recipe");
		}
		if (results.size() > MAX_RESULTS) {
			return DataResult.error(() -> "Too many results for cutting recipe! The maximum quantity of unique results is " + MAX_RESULTS);
		}
		return DataResult.success(List.copyOf(results));
	}, DataResult::success);

	/** Accepts both a registered sound id and an inline {"sound_id": ..} object (upstream used the inline form). */
	private static final Codec<SoundEvent> SOUND_CODEC = SoundEvent.CODEC.xmap(Holder::value, Holder::direct);

	public static final MapCodec<CuttingBoardRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
			Codec.STRING.optionalFieldOf("group", "").forGetter(CuttingBoardRecipe::group),
			SINGLE_INGREDIENT_LIST.fieldOf("ingredients").forGetter(r -> r.input),
			Ingredient.CODEC.fieldOf("tool").forGetter(CuttingBoardRecipe::getTool),
			RESULTS_CODEC.fieldOf("result").forGetter(CuttingBoardRecipe::getRollableResults),
			SOUND_CODEC.optionalFieldOf("sound").forGetter(CuttingBoardRecipe::getSoundEvent)
	).apply(inst, CuttingBoardRecipe::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, CuttingBoardRecipe> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8, CuttingBoardRecipe::group,
			Ingredient.CONTENTS_STREAM_CODEC, r -> r.input,
			Ingredient.CONTENTS_STREAM_CODEC, CuttingBoardRecipe::getTool,
			ChanceResult.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_RESULTS)), CuttingBoardRecipe::getRollableResults,
			SoundEvent.DIRECT_STREAM_CODEC.apply(ByteBufCodecs::optional), CuttingBoardRecipe::getSoundEvent,
			CuttingBoardRecipe::new
	);

	public static final RecipeSerializer<CuttingBoardRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	private final String group;
	private final Ingredient input;
	private final Ingredient tool;
	private final List<ChanceResult> results;
	private final Optional<SoundEvent> soundEvent;
	private @Nullable PlacementInfo placementInfo;

	public CuttingBoardRecipe(String group, Ingredient input, Ingredient tool, List<ChanceResult> results, Optional<SoundEvent> soundEvent) {
		this.group = group;
		this.input = input;
		this.tool = tool;
		this.results = List.copyOf(results);
		this.soundEvent = soundEvent;
	}

	@Override
	public boolean matches(CuttingBoardRecipeInput input, Level level) {
		return this.input.test(input.item()) && this.tool.test(input.tool());
	}

	@Override
	public ItemStack assemble(CuttingBoardRecipeInput inv) {
		return this.results.getFirst().stack();
	}

	@Override
	public boolean isSpecial() {
		return true;
	}

	@Override
	public boolean showNotification() {
		return false;
	}

	@Override
	public String group() {
		return this.group;
	}

	/** Upstream name kept for ported callers. */
	public String getGroup() {
		return this.group;
	}

	public Ingredient getInput() {
		return this.input;
	}

	/** Upstream returned a one-element NonNullList; 26.4 recipes no longer expose getIngredients(). */
	public List<Ingredient> getIngredients() {
		return List.of(this.input);
	}

	public Ingredient getTool() {
		return this.tool;
	}

	/** Replacement for upstream {@code getResultItem(HolderLookup.Provider)}: the first result. */
	public ItemStack getResultItem() {
		return this.results.getFirst().stack();
	}

	public List<ItemStack> getResults() {
		return this.results.stream().map(ChanceResult::stack).toList();
	}

	public List<ChanceResult> getRollableResults() {
		return this.results;
	}

	public List<ItemStack> rollResults(RandomSource random, int fortuneLevel) {
		List<ItemStack> rolled = new ArrayList<>();
		for (ChanceResult output : this.results) {
			ItemStack stack = output.rollOutput(random, fortuneLevel);
			if (!stack.isEmpty())
				rolled.add(stack);
		}
		return rolled;
	}

	/** Upstream signature (the inventory argument was unused). */
	public List<ItemStack> rollResults(RandomSource random, int fortuneLevel, @Nullable RecipeWrapper inventory) {
		return rollResults(random, fortuneLevel);
	}

	public Optional<SoundEvent> getSoundEvent() {
		return this.soundEvent;
	}

	@Override
	public PlacementInfo placementInfo() {
		if (this.placementInfo == null) {
			this.placementInfo = PlacementInfo.create(this.input);
		}
		return this.placementInfo;
	}

	@Override
	public RecipeBookCategory recipeBookCategory() {
		return ModRecipeTypes.CUTTING_CATEGORY.get();
	}

	@Override
	public RecipeSerializer<CuttingBoardRecipe> getSerializer() {
		return SERIALIZER;
	}

	@Override
	public RecipeType<CuttingBoardRecipe> getType() {
		return ModRecipeTypes.CUTTING.get();
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		CuttingBoardRecipe that = (CuttingBoardRecipe) o;
		return group.equals(that.group)
				&& input.equals(that.input)
				&& tool.equals(that.tool)
				&& results.equals(that.results)
				&& Objects.equals(soundEvent, that.soundEvent);
	}

	@Override
	public int hashCode() {
		return Objects.hash(group, input, tool, results, soundEvent);
	}
}
