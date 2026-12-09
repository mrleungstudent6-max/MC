package vectorwing.farmersdelight.common.registry;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import vectorwing.farmersdelight.common.Configuration;
import vectorwing.farmersdelight.common.utility.RecipeUtils;

import java.util.Map;

/**
 * FD chest loot tables, injected into vanilla chests. Replaces the upstream {@code add_loot_table} global loot modifiers
 * (gated by {@code neoforge:loot_table_id}) with {@link LootTableEvents#MODIFY}: one extra pool rolling the FD table once.
 */
public class ModChestLootTables
{
	public static final ResourceKey<LootTable> ABANDONED_MINESHAFT = register("chests/fd_abandoned_mineshaft");
	public static final ResourceKey<LootTable> BASTION_HOGLIN_STABLE = register("chests/fd_bastion_hoglin_stable");
	public static final ResourceKey<LootTable> BASTION_TREASURE = register("chests/fd_bastion_treasure");
	public static final ResourceKey<LootTable> END_CITY_TREASURE = register("chests/fd_end_city_treasure");
	public static final ResourceKey<LootTable> PILLAGER_OUTPOST = register("chests/fd_pillager_outpost");
	public static final ResourceKey<LootTable> RUINED_PORTAL = register("chests/fd_ruined_portal");
	public static final ResourceKey<LootTable> SHIPWRECK_SUPPLY = register("chests/fd_shipwreck_supply");
	public static final ResourceKey<LootTable> SIMPLE_DUNGEON = register("chests/fd_simple_dungeon");
	public static final ResourceKey<LootTable> VILLAGE_BUTCHER = register("chests/fd_village_butcher");
	public static final ResourceKey<LootTable> VILLAGE_DESERT_HOUSE = register("chests/fd_village_desert_house");
	public static final ResourceKey<LootTable> VILLAGE_PLAINS_HOUSE = register("chests/fd_village_plains_house");
	public static final ResourceKey<LootTable> VILLAGE_SAVANNA_HOUSE = register("chests/fd_village_savanna_house");
	public static final ResourceKey<LootTable> VILLAGE_SNOWY_HOUSE = register("chests/fd_village_snowy_house");
	public static final ResourceKey<LootTable> VILLAGE_TAIGA_HOUSE = register("chests/fd_village_taiga_house");

	/** Vanilla chest table -> FD table injected into it (from upstream data/farmersdelight/loot_modifiers/add_loot_*.json). */
	public static final Map<ResourceKey<LootTable>, ResourceKey<LootTable>> CHEST_INJECTIONS = Map.ofEntries(
			Map.entry(BuiltInLootTables.ABANDONED_MINESHAFT, ABANDONED_MINESHAFT),
			Map.entry(BuiltInLootTables.BASTION_HOGLIN_STABLE, BASTION_HOGLIN_STABLE),
			Map.entry(BuiltInLootTables.BASTION_TREASURE, BASTION_TREASURE),
			Map.entry(BuiltInLootTables.END_CITY_TREASURE, END_CITY_TREASURE),
			Map.entry(BuiltInLootTables.PILLAGER_OUTPOST, PILLAGER_OUTPOST),
			Map.entry(BuiltInLootTables.RUINED_PORTAL, RUINED_PORTAL),
			Map.entry(BuiltInLootTables.SHIPWRECK_SUPPLY, SHIPWRECK_SUPPLY),
			Map.entry(BuiltInLootTables.SIMPLE_DUNGEON, SIMPLE_DUNGEON),
			Map.entry(BuiltInLootTables.VILLAGE_BUTCHER, VILLAGE_BUTCHER),
			Map.entry(BuiltInLootTables.VILLAGE_DESERT_HOUSE, VILLAGE_DESERT_HOUSE),
			Map.entry(BuiltInLootTables.VILLAGE_PLAINS_HOUSE, VILLAGE_PLAINS_HOUSE),
			Map.entry(BuiltInLootTables.VILLAGE_SAVANNA_HOUSE, VILLAGE_SAVANNA_HOUSE),
			Map.entry(BuiltInLootTables.VILLAGE_SNOWY_HOUSE, VILLAGE_SNOWY_HOUSE),
			Map.entry(BuiltInLootTables.VILLAGE_TAIGA_HOUSE, VILLAGE_TAIGA_HOUSE)
	);

	private static ResourceKey<LootTable> register(String id) {
		return ResourceKey.create(Registries.LOOT_TABLE, RecipeUtils.FDLocation(id));
	}

	private static boolean registered = false;

	public static synchronized void register() {
		if (registered) return;
		registered = true;

		LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
			ResourceKey<LootTable> fdTable = CHEST_INJECTIONS.get(key);
			// Like the upstream GLM (matched by table id only), this also applies when a data pack replaced the vanilla table.
			if (fdTable != null && Configuration.GENERATE_FD_CHEST_LOOT.get()) {
				tableBuilder.withPool(LootPool.lootPool().add(NestedLootTable.lootTableReference(lookupTable(registries, fdTable))));
			}
		});
	}

	private static net.minecraft.core.Holder<LootTable> lookupTable(HolderLookup.Provider registries, ResourceKey<LootTable> key) {
		// Fabric passes a provider whose loot table lookup hands out (possibly not yet bound) references, like JSON references.
		return registries.getOrThrow(key);
	}
}
