package vectorwing.farmersdelight.common.utility;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

public class RecipeUtils
{
	/**
	 * 26.4 has no generic {@code Recipe#getResultItem}. Returns the display result of FD recipes, or EMPTY for others.
	 * (Upstream read it through the client level's registry access; no registry access is needed any more.)
	 */
	public static ItemStack getResultItem(Recipe<?> recipe) {
		if (recipe instanceof CookingPotRecipe cooking) {
			return cooking.getResultItem();
		}
		if (recipe instanceof CuttingBoardRecipe cutting) {
			return cutting.getResultItem();
		}
		return ItemStack.EMPTY;
	}

	public static Identifier FDLocation(String name) {
		return Identifier.fromNamespaceAndPath(FarmersDelight.MODID, name);
	}

	/**
	 * Shapeless matching: true if each input stack can be assigned to a distinct predicate (ingredient) and vice versa.
	 * Replaces NeoForge's {@code RecipeMatcher.findMatches}. Uses {@link Ingredient#test} so Fabric custom ingredients
	 * (fabric:any / fabric:difference / components) are honoured. Simple augmenting-path bipartite matching.
	 */
	public static boolean matchesUnordered(List<ItemStack> inputs, List<? extends Predicate<ItemStack>> ingredients) {
		int n = inputs.size();
		if (n != ingredients.size()) {
			return false;
		}
		boolean[][] fits = new boolean[n][n];
		for (int i = 0; i < n; i++) {
			for (int j = 0; j < n; j++) {
				fits[i][j] = ingredients.get(j).test(inputs.get(i));
			}
		}
		int[] ingredientToInput = new int[n];
		Arrays.fill(ingredientToInput, -1);
		for (int i = 0; i < n; i++) {
			if (!augment(i, fits, ingredientToInput, new boolean[n])) {
				return false;
			}
		}
		return true;
	}

	private static boolean augment(int input, boolean[][] fits, int[] ingredientToInput, boolean[] visited) {
		for (int j = 0; j < ingredientToInput.length; j++) {
			if (fits[input][j] && !visited[j]) {
				visited[j] = true;
				if (ingredientToInput[j] < 0 || augment(ingredientToInput[j], fits, ingredientToInput, visited)) {
					ingredientToInput[j] = input;
					return true;
				}
			}
		}
		return false;
	}
}
