package vectorwing.farmersdelight.common.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import vectorwing.farmersdelight.client_shared.CookingPotRecipeBookTab;
import vectorwing.farmersdelight.common.crafting.display.CookingPotRecipeDisplay;
import vectorwing.farmersdelight.common.registry.ModItems;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;
import vectorwing.farmersdelight.common.utility.RecipeUtils;
import vectorwing.farmersdelight.compat.items.RecipeWrapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * JSON (26.4):
 * <pre>
 * { "type": "farmersdelight:cooking", "group"?: "", "recipe_book_tab"?: "meals|drinks|misc",
 *   "ingredients": [ingredient x1..6], "result": {"id": "..", "count"?: n},
 *   "container"?: {"id": ".."}, "experience"?: 0.0, "cookingtime"?: 200 }
 * </pre>
 */
public class CookingPotRecipe implements Recipe<RecipeWrapper>
{
	public static final int INPUT_SLOTS = 6;

	public static final MapCodec<CookingPotRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
			Codec.STRING.optionalFieldOf("group", "").forGetter(CookingPotRecipe::group),
			CookingPotRecipeBookTab.CODEC.optionalFieldOf("recipe_book_tab", CookingPotRecipeBookTab.MISC).forGetter(r -> r.tab),
			Ingredient.CODEC.listOf(1, INPUT_SLOTS).fieldOf("ingredients").forGetter(r -> r.inputItems),
			ItemStackTemplate.CODEC.fieldOf("result").forGetter(r -> r.output),
			ItemStackTemplate.CODEC.optionalFieldOf("container").forGetter(r -> r.containerOverride),
			Codec.FLOAT.optionalFieldOf("experience", 0.0F).forGetter(CookingPotRecipe::getExperience),
			Codec.INT.optionalFieldOf("cookingtime", 200).forGetter(CookingPotRecipe::getCookTime)
	).apply(inst, CookingPotRecipe::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, CookingPotRecipe> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8, CookingPotRecipe::group,
			ByteBufCodecs.STRING_UTF8.map(CookingPotRecipe::tabFromName, CookingPotRecipeBookTab::toString), r -> r.tab,
			Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list(INPUT_SLOTS)), r -> r.inputItems,
			ItemStackTemplate.STREAM_CODEC, r -> r.output,
			ItemStackTemplate.STREAM_CODEC.apply(ByteBufCodecs::optional), r -> r.containerOverride,
			ByteBufCodecs.FLOAT, CookingPotRecipe::getExperience,
			ByteBufCodecs.VAR_INT, CookingPotRecipe::getCookTime,
			CookingPotRecipe::new
	);

	public static final RecipeSerializer<CookingPotRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	private final String group;
	private final CookingPotRecipeBookTab tab;
	private final List<Ingredient> inputItems;
	private final ItemStackTemplate output;
	private final Optional<ItemStackTemplate> containerOverride;
	private final @Nullable ItemStackTemplate container;
	private final float experience;
	private final int cookTime;
	private @Nullable PlacementInfo placementInfo;

	public CookingPotRecipe(String group, @Nullable CookingPotRecipeBookTab tab, List<Ingredient> inputItems, ItemStackTemplate output, Optional<ItemStackTemplate> container, float experience, int cookTime) {
		this.group = group;
		this.tab = tab != null ? tab : CookingPotRecipeBookTab.MISC;
		this.inputItems = List.copyOf(inputItems);
		this.output = output;
		this.containerOverride = container;
		// Upstream: an explicit container wins; otherwise the result's crafting remainder (e.g. bowl) is the container.
		this.container = container.orElseGet(() -> output.item().value().getCraftingRemainder());
		this.experience = experience;
		this.cookTime = cookTime;
	}

	private static CookingPotRecipeBookTab tabFromName(String name) {
		CookingPotRecipeBookTab tab = CookingPotRecipeBookTab.findByName(name);
		return tab != null ? tab : CookingPotRecipeBookTab.MISC;
	}

	@Override
	public String group() {
		return this.group;
	}

	/** Upstream name kept for ported callers. */
	public String getGroup() {
		return this.group;
	}

	public CookingPotRecipeBookTab getRecipeBookTab() {
		return this.tab;
	}

	public List<Ingredient> getIngredients() {
		return this.inputItems;
	}

	public ItemStackTemplate getResult() {
		return this.output;
	}

	/** Replacement for upstream {@code getResultItem(HolderLookup.Provider)}: a fresh copy of the result. */
	public ItemStack getResultItem() {
		return this.output.create();
	}

	/** The container the meal is served in (explicit {@code container}, or the result's crafting remainder), or EMPTY. */
	public ItemStack getOutputContainer() {
		return this.container != null ? this.container.create() : ItemStack.EMPTY;
	}

	/** The container explicitly specified in the recipe JSON, or EMPTY. */
	public ItemStack getContainerOverride() {
		return this.containerOverride.map(ItemStackTemplate::create).orElse(ItemStack.EMPTY);
	}

	@Override
	public ItemStack assemble(RecipeWrapper inv) {
		return this.output.create();
	}

	public float getExperience() {
		return this.experience;
	}

	public int getCookTime() {
		return this.cookTime;
	}

	@Override
	public boolean matches(RecipeWrapper inv, Level level) {
		List<ItemStack> inputs = new ArrayList<>();
		int slots = Math.min(INPUT_SLOTS, inv.size());
		for (int j = 0; j < slots; ++j) {
			ItemStack itemstack = inv.getItem(j);
			if (!itemstack.isEmpty()) {
				inputs.add(itemstack);
			}
		}
		return inputs.size() == this.inputItems.size() && RecipeUtils.matchesUnordered(inputs, this.inputItems);
	}

	@Override
	public boolean showNotification() {
		return true;
	}

	@Override
	public PlacementInfo placementInfo() {
		if (this.placementInfo == null) {
			this.placementInfo = PlacementInfo.create(this.inputItems);
		}
		return this.placementInfo;
	}

	/**
	 * 26.4 recipe book: without a display the recipe is never sent to the client recipe book.
	 * Ingredients map in order onto the 3x2 input grid (slots 0-5).
	 */
	@Override
	public List<RecipeDisplay> display() {
		return List.of(new CookingPotRecipeDisplay(
				this.inputItems.stream().map(Ingredient::display).toList(),
				this.container != null ? new SlotDisplay.ItemStackSlotDisplay(this.container) : SlotDisplay.Empty.INSTANCE,
				new SlotDisplay.ItemStackSlotDisplay(this.output),
				new SlotDisplay.ItemSlotDisplay(ModItems.COOKING_POT.get()),
				this.cookTime,
				this.experience
		));
	}

	@Override
	public RecipeBookCategory recipeBookCategory() {
		return switch (this.tab) {
			case MEALS -> ModRecipeTypes.COOKING_MEALS.get();
			case DRINKS -> ModRecipeTypes.COOKING_DRINKS.get();
			case MISC -> ModRecipeTypes.COOKING_MISC.get();
		};
	}

	@Override
	public RecipeSerializer<CookingPotRecipe> getSerializer() {
		return SERIALIZER;
	}

	@Override
	public RecipeType<CookingPotRecipe> getType() {
		return ModRecipeTypes.COOKING.get();
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		CookingPotRecipe that = (CookingPotRecipe) o;
		return Float.compare(that.experience, experience) == 0
				&& cookTime == that.cookTime
				&& group.equals(that.group)
				&& tab == that.tab
				&& inputItems.equals(that.inputItems)
				&& output.equals(that.output)
				&& Objects.equals(container, that.container);
	}

	@Override
	public int hashCode() {
		return Objects.hash(group, tab, inputItems, output, container, experience, cookTime);
	}
}
