package vectorwing.farmersdelight.common.loot.modifier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import vectorwing.farmersdelight.common.utility.RecipeUtils;

import java.util.List;

/**
 * Fabric replacement for NeoForge global loot modifiers. Entries live in the reloadable dynamic registry
 * {@code farmersdelight:loot_modifiers} and are applied in {@code LootTableEvents.MODIFY_DROPS}
 * (see {@link vectorwing.farmersdelight.common.registry.ModLootModifiers}).
 * <p>
 * JSON: {@code {"type": "farmersdelight:add_item|replace_item|pastry_slicing", "conditions": [<26.4 loot conditions>], ...}}
 */
public interface FDLootModifier
{
	ResourceKey<Registry<FDLootModifier>> REGISTRY_KEY = ResourceKey.createRegistryKey(RecipeUtils.FDLocation("loot_modifiers"));

	Codec<List<LootItemCondition>> CONDITIONS_CODEC = LootItemCondition.DIRECT_CODEC.listOf();

	Codec<FDLootModifier> CODEC = Identifier.CODEC.partialDispatch("type",
			modifier -> DataResult.success(modifier.type()),
			type -> {
				MapCodec<? extends FDLootModifier> codec = codecFor(type);
				return codec != null ? DataResult.success(codec) : DataResult.error(() -> "Unknown Farmer's Delight loot modifier type: " + type);
			});

	/** Resolved lazily (not a static map) to avoid class-initialisation cycles with the implementations. */
	static MapCodec<? extends FDLootModifier> codecFor(Identifier type) {
		if (type.equals(AddItemModifier.TYPE)) return AddItemModifier.CODEC;
		if (type.equals(ReplaceItemModifier.TYPE)) return ReplaceItemModifier.CODEC;
		if (type.equals(PastrySlicingModifier.TYPE)) return PastrySlicingModifier.CODEC;
		return null;
	}

	Identifier type();

	List<LootItemCondition> conditions();

	/** Mutates {@code generatedLoot} in place. Only called when all {@link #conditions()} pass. */
	void doApply(List<ItemStack> generatedLoot, LootContext context);

	default void apply(List<ItemStack> generatedLoot, LootContext context) {
		for (LootItemCondition condition : conditions()) {
			if (!condition.test(context)) {
				return;
			}
		}
		doApply(generatedLoot, context);
	}

	/** Adds {@code stack} to the loot, split into max-size stacks (upstream AddItemModifier logic). */
	static void addSplit(List<ItemStack> generatedLoot, ItemStack addedStack) {
		if (addedStack.getCount() < addedStack.getMaxStackSize()) {
			generatedLoot.add(addedStack);
		} else {
			int i = addedStack.getCount();
			while (i > 0) {
				ItemStack subStack = addedStack.copy();
				subStack.setCount(Math.min(addedStack.getMaxStackSize(), i));
				i -= subStack.getCount();
				generatedLoot.add(subStack);
			}
		}
	}
}
