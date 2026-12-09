package vectorwing.farmersdelight.common.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;
import vectorwing.farmersdelight.common.crafting.DoughRecipe;
import vectorwing.farmersdelight.common.crafting.FoodServingRecipe;
import vectorwing.farmersdelight.compat.DeferredRegister;

import java.util.function.Supplier;

/** 26.4: {@link RecipeSerializer} is a record of (MapCodec, StreamCodec). */
public class ModRecipeSerializers
{
	public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, FarmersDelight.MODID);

	public static final Supplier<RecipeSerializer<CookingPotRecipe>> COOKING = RECIPE_SERIALIZERS.register("cooking", () -> CookingPotRecipe.SERIALIZER);
	public static final Supplier<RecipeSerializer<CuttingBoardRecipe>> CUTTING = RECIPE_SERIALIZERS.register("cutting", () -> CuttingBoardRecipe.SERIALIZER);
	public static final Supplier<RecipeSerializer<FoodServingRecipe>> FOOD_SERVING = RECIPE_SERIALIZERS.register("food_serving", () -> FoodServingRecipe.SERIALIZER);
	public static final Supplier<RecipeSerializer<DoughRecipe>> DOUGH = RECIPE_SERIALIZERS.register("dough", () -> DoughRecipe.SERIALIZER);

	/** Forces class loading (registration happens in the static initializers). */
	public static void init() {
		RECIPE_SERIALIZERS.register();
	}
}
