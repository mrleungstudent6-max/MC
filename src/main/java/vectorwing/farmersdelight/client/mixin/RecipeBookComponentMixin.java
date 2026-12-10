package vectorwing.farmersdelight.client.mixin;

import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.world.item.crafting.ExtendedRecipeBookCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vectorwing.farmersdelight.client.recipebook.CookingPotSearchCategory;

/**
 * Gives the cooking pot search tab the same treatment as vanilla's {@code SearchRecipeBookCategory} tabs: never
 * animated as "new". (NeoForge already always shows tabs of search categories registered through
 * {@code RegisterRecipeBookSearchCategoriesEvent}, but only skips the "new" animation for vanilla's own enum.)
 */
@Mixin(RecipeBookComponent.class)
public abstract class RecipeBookComponentMixin
{
	@Inject(method = "hasNewRecipes", at = @At("HEAD"), cancellable = true)
	private void farmersdelight$noCookingSearchTabAnimation(ExtendedRecipeBookCategory category, boolean isFiltering, CallbackInfoReturnable<Boolean> cir) {
		if (category == CookingPotSearchCategory.INSTANCE) {
			cir.setReturnValue(false);
		}
	}
}
