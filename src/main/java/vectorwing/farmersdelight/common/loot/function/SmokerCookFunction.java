package vectorwing.farmersdelight.common.loot.function;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import vectorwing.farmersdelight.common.utility.RecipeUtils;

import java.util.Optional;

/** Loot function {@code farmersdelight:smoker_cook}: like vanilla furnace_smelt, but using smoking recipes. */
public class SmokerCookFunction extends LootItemConditionalFunction
{
	public static final Identifier ID = RecipeUtils.FDLocation("smoker_cook");
	public static final MapCodec<SmokerCookFunction> CODEC = RecordCodecBuilder.mapCodec(
			inst -> commonFields(inst).apply(inst, SmokerCookFunction::new)
	);

	protected SmokerCookFunction(Optional<Holder<LootItemCondition>> condition) {
		super(condition);
	}

	public static Builder<?> builder() {
		return simpleBuilder(SmokerCookFunction::new);
	}

	@Override
	protected ItemStack run(ItemStack stack, LootContext context) {
		if (stack.isEmpty()) {
			return stack;
		}

		SingleRecipeInput input = new SingleRecipeInput(stack);
		Optional<RecipeHolder<SmokingRecipe>> recipe = context.getLevel().recipeAccess().getRecipeFor(RecipeType.SMOKING, input, context.getLevel());
		if (recipe.isPresent()) {
			ItemStack resultStack = recipe.get().value().assemble(input);
			if (!resultStack.isEmpty()) {
				resultStack.setCount(resultStack.getCount() * stack.getCount());
				return resultStack;
			}
		}

		return stack;
	}

	@Override
	protected void validateCustom(ValidationContext context) {
	}

	@Override
	public MapCodec<SmokerCookFunction> codec() {
		return CODEC;
	}
}
