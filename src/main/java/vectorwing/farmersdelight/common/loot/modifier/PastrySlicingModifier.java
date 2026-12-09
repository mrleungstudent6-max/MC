package vectorwing.farmersdelight.common.loot.modifier;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import vectorwing.farmersdelight.common.block.PieBlock;
import vectorwing.farmersdelight.common.utility.RecipeUtils;

import java.util.List;

/**
 * This loot modifier drops a slice for every remaining bite of a broken pastry block.
 * If the block is a CakeBlock, it drops up to 7 slices.
 * If the block is a PieBlock, it drops up to 4 slices.
 * Otherwise, this does nothing.
 * JSON: {@code {"type": "farmersdelight:pastry_slicing", "conditions": [..], "slice": "<id>"}}
 */
public record PastrySlicingModifier(List<LootItemCondition> conditions, Item pastrySlice) implements FDLootModifier
{
	public static final Identifier TYPE = RecipeUtils.FDLocation("pastry_slicing");
	public static final MapCodec<PastrySlicingModifier> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
			FDLootModifier.CONDITIONS_CODEC.fieldOf("conditions").forGetter(PastrySlicingModifier::conditions),
			BuiltInRegistries.ITEM.byNameCodec().fieldOf("slice").forGetter(PastrySlicingModifier::pastrySlice)
	).apply(inst, PastrySlicingModifier::new));

	public static final int MAX_CAKE_BITES = 7;
	public static final int MAX_PIE_BITES = 4;

	@Override
	public Identifier type() {
		return TYPE;
	}

	@Override
	public void doApply(List<ItemStack> generatedLoot, LootContext context) {
		BlockState state = context.getOptional(LootContextParams.BLOCK_STATE);
		if (state != null) {
			Block targetBlock = state.getBlock();
			if (targetBlock instanceof CakeBlock) {
				int bites = state.getValue(CakeBlock.BITES);
				generatedLoot.add(new ItemStack(pastrySlice, MAX_CAKE_BITES - bites));
			} else if (targetBlock instanceof PieBlock) {
				int bites = state.getValue(PieBlock.BITES);
				generatedLoot.add(new ItemStack(pastrySlice, MAX_PIE_BITES - bites));
			}
		}
	}
}
