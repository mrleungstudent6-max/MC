package vectorwing.farmersdelight.common.registry;

import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.loot.modifier.FDLootModifier;

import java.util.List;
import java.util.Optional;

/**
 * Fabric replacement for NeoForge's GLM serializer registry.
 * <ul>
 *     <li>The modifier JSONs are entries of the reloadable dynamic registry {@link FDLootModifier#REGISTRY_KEY}
 *     ({@code farmersdelight:loot_modifiers}). Fabric prefixes directories of non-vanilla registries with the registry
 *     namespace, so the files are read from {@code data/<namespace>/farmersdelight/loot_modifiers/*.json}.</li>
 *     <li>They are applied to every loot roll through {@link LootTableEvents#MODIFY_DROPS}, which wraps
 *     {@code LootTable#getRandomItemsRaw} (same scope as NeoForge GLMs).</li>
 *     <li>The upstream {@code add_loot_table} chest modifiers are replaced by {@link ModChestLootTables}.</li>
 * </ul>
 */
public class ModLootModifiers
{
	private static boolean registered = false;

	public static synchronized void register() {
		if (registered) return;
		registered = true;

		DynamicRegistries.registerReloadable(FDLootModifier.REGISTRY_KEY, FDLootModifier.CODEC);
		LootTableEvents.MODIFY_DROPS.register(ModLootModifiers::applyModifiers);
	}

	private static void applyModifiers(Holder<LootTable> table, LootContext context, List<ItemStack> drops) {
		MinecraftServer server = context.getLevel().getServer();
		if (server == null) {
			return;
		}
		// TODO(verify): that Fabric's reloadable registries are part of ReloadableServerRegistries.Holder#lookup()
		// (vanilla concatenates all RELOADABLE_REGISTRIES, which Fabric's RegistryDataLoader mixin extends).
		Optional<? extends HolderLookup.RegistryLookup<FDLootModifier>> lookup = server.reloadableRegistries().lookup().lookup(FDLootModifier.REGISTRY_KEY);
		if (lookup.isEmpty()) {
			return;
		}
		lookup.get().listElements().forEach(holder -> {
			try {
				holder.value().apply(drops, context);
			} catch (RuntimeException e) {
				FarmersDelight.LOGGER.error("Failed to apply loot modifier {}", holder.key().identifier(), e);
			}
		});
	}
}
