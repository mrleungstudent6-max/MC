package vectorwing.farmersdelight.common.loot.modifier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import vectorwing.farmersdelight.common.utility.RecipeUtils;

import java.util.List;

/**
 * This loot modifier removes all instances of the specified item, replacing it by another specified addition.
 * JSON: {@code {"type": "farmersdelight:replace_item", "conditions": [..], "removed_item": "<id>", "added_item": "<id>", "count"?: 1}}
 */
public record ReplaceItemModifier(List<LootItemCondition> conditions, Item removedItem, Item addedItem, int addedCount) implements FDLootModifier
{
	public static final Identifier TYPE = RecipeUtils.FDLocation("replace_item");
	public static final MapCodec<ReplaceItemModifier> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
			FDLootModifier.CONDITIONS_CODEC.fieldOf("conditions").forGetter(ReplaceItemModifier::conditions),
			BuiltInRegistries.ITEM.byNameCodec().fieldOf("removed_item").forGetter(ReplaceItemModifier::removedItem),
			BuiltInRegistries.ITEM.byNameCodec().fieldOf("added_item").forGetter(ReplaceItemModifier::addedItem),
			Codec.INT.optionalFieldOf("count", 1).forGetter(ReplaceItemModifier::addedCount)
	).apply(inst, ReplaceItemModifier::new));

	@Override
	public Identifier type() {
		return TYPE;
	}

	@Override
	public void doApply(List<ItemStack> generatedLoot, LootContext context) {
		// Upstream removed inside forEach (a CME risk); removeIf has the intended effect.
		generatedLoot.removeIf(item -> item.is(removedItem));
		FDLootModifier.addSplit(generatedLoot, new ItemStack(addedItem, addedCount));
	}
}
