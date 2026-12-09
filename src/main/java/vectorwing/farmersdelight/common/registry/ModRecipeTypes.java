package vectorwing.farmersdelight.common.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeType;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;
import vectorwing.farmersdelight.compat.DeferredRegister;

import java.util.function.Supplier;

public class ModRecipeTypes
{
	public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, FarmersDelight.MODID);

	public static final Supplier<RecipeType<CookingPotRecipe>> COOKING = RECIPE_TYPES.register("cooking", () -> registerRecipeType("cooking"));
	public static final Supplier<RecipeType<CuttingBoardRecipe>> CUTTING = RECIPE_TYPES.register("cutting", () -> registerRecipeType("cutting"));

	/**
	 * 26.4: recipe book categories are a registry ({@code BuiltInRegistries.RECIPE_BOOK_CATEGORY}).
	 * One per upstream CookingPotRecipeBookTab, plus one for cutting board recipes (which are not shown in a book).
	 */
	public static final DeferredRegister<RecipeBookCategory> RECIPE_BOOK_CATEGORIES = DeferredRegister.create(Registries.RECIPE_BOOK_CATEGORY, FarmersDelight.MODID);

	public static final Supplier<RecipeBookCategory> COOKING_MEALS = RECIPE_BOOK_CATEGORIES.register("cooking_meals", RecipeBookCategory::new);
	public static final Supplier<RecipeBookCategory> COOKING_DRINKS = RECIPE_BOOK_CATEGORIES.register("cooking_drinks", RecipeBookCategory::new);
	public static final Supplier<RecipeBookCategory> COOKING_MISC = RECIPE_BOOK_CATEGORIES.register("cooking_misc", RecipeBookCategory::new);
	public static final Supplier<RecipeBookCategory> CUTTING_CATEGORY = RECIPE_BOOK_CATEGORIES.register("cutting", RecipeBookCategory::new);

	public static <T extends Recipe<?>> RecipeType<T> registerRecipeType(final String identifier) {
		return new RecipeType<>()
		{
			public String toString() {
				return FarmersDelight.MODID + ":" + identifier;
			}
		};
	}

	/** Forces class loading (registration happens in the static initializers). */
	public static void init() {
		RECIPE_BOOK_CATEGORIES.register();
		RECIPE_TYPES.register();
	}
}
