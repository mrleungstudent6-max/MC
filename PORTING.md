# Farmer's Delight – Fabric 26.4 port

Unofficial Fabric port of https://github.com/vectorwing/FarmersDelight (NeoForge 1.21.1, MIT).
Design notes: `docs/BLUEPRINT.md`. Data conversion scripts: `tools/convert_data/`, asset tools: `tools/`.

## Status (honest)
- [x] Builds with Fabric Loom 1.19 / Java 25 (`./gradlew build`)
- [x] Dedicated server boots, all registries + mixins + data packs load with no errors, `/reload` works
- [x] Console smoke tests: block entities create/save (cooking pot, stove, cutting board, basket, cabinet), crops/soil/pie place, rotten tomato summons, cabbage loot table, chest loot works
- [ ] **Client never launched** (models, textures, GUI, renderers, signs unverified)
- [ ] No gameplay testing (cooking, hopper transfer, tools, food effects)
- [ ] Wild crop features: `/place feature` failed when tested at arbitrary height; needs a surface test

## Known gaps / TODO
- Mixins not written: backstab damage hook, knife knockback, nourishment exhaustion reset, dispenser hook for cutting board (`CuttingBoardDispenseBehavior.prependTo`), village pool accessor (currently reflection)
- Skillet item rendering (ingredient on pan, flip animation/arm pose) is a placeholder
- Cooking pot recipe book: server logic minimal, client UI missing
- Villager trade data missing (see `common/event/VillagerEvents.java`)
- Loot modifiers registry path may need `data/farmersdelight/farmersdelight/loot_modifiers/` (see D note in blueprint) – verify
- Registry aliases (old save compatibility) have no 26.4 equivalent
- Milk/hot cocoa remove any (harmful) effect (26.4 has no cure concept)
- JEI/EMI/REI not ported; CraftTweaker and Create/IE/Silent Gear integration recipes dropped
- Search `TODO(port)` / `TODO(verify)` in the source for item-level notes

## Layout
- `src/main/java` common code; `compat/` = small shims replacing NeoForge APIs (DeferredRegister, item handlers)
- `src/client` client-only code; `client_shared` = classes needed by both
- `port/neoforge-src` upstream sources kept for reference while porting (safe to delete when done)
