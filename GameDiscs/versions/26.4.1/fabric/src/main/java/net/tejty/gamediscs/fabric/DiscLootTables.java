package net.tejty.gamediscs.fabric;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.TagEntry;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.tejty.gamediscs.GameDiscsMod;

import java.util.Set;

/**
 * Fabric has no global loot modifiers, add the pools to the vanilla loot tables instead.
 */
public class DiscLootTables {
    private static final float CHEST_CHANCE = 0.3f;
    private static final Set<String> CHESTS = Set.of(
            "simple_dungeon", "stronghold_corridor", "stronghold_crossing", "stronghold_library", "end_city_treasure",
            "woodland_mansion", "buried_treasure", "ruined_portal", "ancient_city", "ancient_city_ice_box",
            "abandoned_mineshaft", "jungle_temple", "desert_pyramid", "bastion_bridge", "bastion_hoglin_stable",
            "bastion_other", "bastion_treasure");
    // These drop a disc when a skeleton kills them
    private static final Set<String> MOBS = Set.of("bee", "slime", "frog", "rabbit");

    private static TagKey<Item> tag(String name) {
        return TagKey.create(Registries.ITEM, GameDiscsMod.id(name));
    }

    public static void register() {
        LootTableEvents.MODIFY.register((key, table, source, registries) -> {
            Identifier id = key.identifier();
            if (!id.getNamespace().equals("minecraft")) return;
            String path = id.getPath();
            if (path.startsWith("chests/") && CHESTS.contains(path.substring("chests/".length()))) {
                table.withPool(LootPool.lootPool()
                        .add(TagEntry.expandTag(registries.lookupOrThrow(Registries.ITEM).getOrThrow(tag("game_discs"))))
                        .when(LootItemRandomChanceCondition.randomChance(CHEST_CHANCE)));
            } else if (path.startsWith("entities/") && MOBS.contains(path.substring("entities/".length()))) {
                String mob = path.substring("entities/".length());
                table.withPool(LootPool.lootPool()
                        .add(TagEntry.expandTag(registries.lookupOrThrow(Registries.ITEM).getOrThrow(tag(mob + "_drops_game_disc"))))
                        .when(LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.ATTACKER,
                                EntityPredicate.Builder.entity().of(registries.lookupOrThrow(Registries.ENTITY_TYPE), EntityTypeTags.SKELETONS))));
            }
        });
    }
}
