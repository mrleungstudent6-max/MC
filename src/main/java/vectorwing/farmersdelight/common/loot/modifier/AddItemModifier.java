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
 * This loot modifier adds an item to the loot table, given the conditions specified.
 * JSON: {@code {"type": "farmersdelight:add_item", "conditions": [..], "item": "<id>", "count"?: 1}}
 */
public record AddItemModifier(List<LootItemCondition> conditions, Item addedItem, int count) implements FDLootModifier
{
	public static final Identifier TYPE = RecipeUtils.FDLocation("add_item");
	public static final MapCodec<AddItemModifier> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
			FDLootModifier.CONDITIONS_CODEC.fieldOf("conditions").forGetter(AddItemModifier::conditions),
			BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(AddItemModifier::addedItem),
			Codec.INT.optionalFieldOf("count", 1).forGetter(AddItemModifier::count)
	).apply(inst, AddItemModifier::new));

	@Override
	public Identifier type() {
		return TYPE;
	}

	@Override
	public void doApply(List<ItemStack> generatedLoot, LootContext context) {
		FDLootModifier.addSplit(generatedLoot, new ItemStack(addedItem, count));
	}
}
