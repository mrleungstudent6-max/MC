package vectorwing.farmersdelight.client.mixin;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.world.item.crafting.ExtendedRecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vectorwing.farmersdelight.client.recipebook.CookingPotSearchCategory;

import java.util.List;

/** Aggregates the cooking pot categories for the cooking pot recipe book's search tab (see {@link CookingPotSearchCategory}). */
@Mixin(ClientRecipeBook.class)
public abstract class ClientRecipeBookMixin
{
	@Inject(method = "getCollection", at = @At("HEAD"), cancellable = true)
	private void farmersdelight$cookingPotSearchCollection(ExtendedRecipeBookCategory category, CallbackInfoReturnable<List<RecipeCollection>> cir) {
		if (category == CookingPotSearchCategory.INSTANCE) {
			ClientRecipeBook self = (ClientRecipeBook) (Object) this;
			ImmutableList.Builder<RecipeCollection> all = ImmutableList.builder();
			for (RecipeBookCategory included : CookingPotSearchCategory.INSTANCE.includedCategories()) {
				all.addAll(self.getCollection(included));
			}
			cir.setReturnValue(all.build());
		}
	}
}
