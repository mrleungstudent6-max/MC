package vectorwing.farmersdelight.common.loot.function;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import vectorwing.farmersdelight.common.block.entity.SkilletBlockEntity;
import vectorwing.farmersdelight.common.utility.RecipeUtils;

import java.util.Optional;

/** Loot function {@code farmersdelight:copy_skillet}: drops the skillet item with its stored ingredient/enchantments. */
public class CopySkilletFunction extends LootItemConditionalFunction
{
	public static final Identifier ID = RecipeUtils.FDLocation("copy_skillet");
	public static final MapCodec<CopySkilletFunction> CODEC = RecordCodecBuilder.mapCodec(
			inst -> commonFields(inst).apply(inst, CopySkilletFunction::new)
	);

	private CopySkilletFunction(Optional<Holder<LootItemCondition>> condition) {
		super(condition);
	}

	public static Builder<?> builder() {
		return simpleBuilder(CopySkilletFunction::new);
	}

	@Override
	protected ItemStack run(ItemStack stack, LootContext context) {
		if (context.getOptional(LootContextParams.BLOCK_ENTITY) instanceof SkilletBlockEntity skillet) {
			stack = skillet.getSkilletAsItem();
		}
		return stack;
	}

	@Override
	protected void validateCustom(ValidationContext context) {
	}

	@Override
	public MapCodec<CopySkilletFunction> codec() {
		return CODEC;
	}
}
