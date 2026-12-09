package vectorwing.farmersdelight.common.registry;

import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.NewDatapackRegistryEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.loot.modifier.FDLootModifier;
import vectorwing.farmersdelight.common.utility.RecipeUtils;

/**
 * Farmer's Delight loot modifiers live in the datapack registry {@code farmersdelight:loot_modifiers}
 * ({@code data/<ns>/farmersdelight/loot_modifiers/*.json}); this single NeoForge global loot modifier applies them all.
 */
public class ModLootModifiers
{
	public static final MapCodec<ApplyAll> APPLY_ALL_CODEC = MapCodec.unit(new ApplyAll());

	public static void registerDataPackRegistry(NewDatapackRegistryEvent event) {
		event.reloadableRegistry(FDLootModifier.REGISTRY_KEY, FDLootModifier.CODEC);
	}

	public static void registerSerializers(RegisterEvent event) {
		event.register(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS,
				helper -> helper.register(RecipeUtils.FDLocation("fd_modifiers"), APPLY_ALL_CODEC));
	}

	public static final class ApplyAll implements IGlobalLootModifier
	{
		@Override
		public ObjectArrayList<ItemStack> apply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
			var server = context.getLevel().getServer();
			if (server == null) return generatedLoot;
			var lookup = server.reloadableRegistries().lookup().lookup(FDLootModifier.REGISTRY_KEY);
			if (lookup.isEmpty()) return generatedLoot;
			lookup.get().listElements().forEach(holder -> {
				try {
					holder.value().apply(generatedLoot, context);
				} catch (RuntimeException e) {
					FarmersDelight.LOGGER.error("Failed to apply loot modifier {}", holder.key().identifier(), e);
				}
			});
			return generatedLoot;
		}

		@Override
		public int priority() {
			return DEFAULT_PRIORITY;
		}

		@Override
		public MapCodec<? extends IGlobalLootModifier> codec() {
			return APPLY_ALL_CODEC;
		}
	}
}
