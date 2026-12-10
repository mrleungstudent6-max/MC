package vectorwing.farmersdelight.client.recipebook;

import net.minecraft.world.item.crafting.ExtendedRecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

import java.util.List;

/**
 * The cooking pot recipe book's "search" (all recipes) tab (upstream: COOKING_SEARCH aggregate category).
 * Registered with NeoForge's {@code RegisterRecipeBookSearchCategoriesEvent} (see FarmersDelightClient), so
 * {@code ClientRecipeBook} aggregates the collections of the three cooking categories for it.
 */
public enum CookingPotSearchCategory implements ExtendedRecipeBookCategory
{
	INSTANCE;

	public List<RecipeBookCategory> includedCategories() {
		return List.of(ModRecipeTypes.COOKING_MEALS.get(), ModRecipeTypes.COOKING_DRINKS.get(), ModRecipeTypes.COOKING_MISC.get());
	}
}
