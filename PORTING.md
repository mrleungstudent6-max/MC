# Farmer's Delight – NeoForge 26.4 port

Unofficial NeoForge 26.4 (26.4.0.2-beta) port of https://github.com/vectorwing/FarmersDelight (NeoForge 1.21.1, MIT).
It was derived from the Fabric 26.4 port (branch `claude/fabric-26.4-port`), so some code still uses small
Fabric-shaped shims in `compat/` (DeferredRegister, event hooks) that are driven by NeoForge events.
Design notes: `docs/BLUEPRINT.md`. Data conversion scripts: `tools/convert_data/`, asset tools: `tools/`.

## Status (honest)
- [x] Builds with ModDevGradle / Java 25 (`./gradlew build`)
- [x] Dedicated server self-test (`-Dfd.selftest=true`, see below): 683 checks, 0 failures. Covers registries, lang keys,
  all 28 cooking pot + 105 cutting board recipes (cooked/cut in placed block entities), recipe book server side
  (display type, categories, network round trip, placement incl. the vanilla place-recipe packet handler), loot
  (FD loot modifiers, NeoForge global loot modifiers incl. chest loot only reaching its target table), crops,
  worldgen through NeoForge biome modifiers, villager trades and their `neoforge:conditions`, village pools, all
  mixins (dispenser, backstab, knife knockback, nourishment, rope fence, pumpkin pie), the 3 datafix mixins (data
  passed through the real DataFixer), item transfer through `Capabilities.Item.BLOCK` (ResourceHandler/Transaction)
- [ ] **Client never launched** (no GPU in the build container): models, textures, GUI, recipe book UI, meal-slot
  "served on" tooltip, skillet item model (ingredient on pan, flip), skillet arm pose, hide-break-progress, the client
  mixins and the client event registrations are compiled but UNVERIFIED (a wrong client mixin target would only
  show up when a client starts)
- [ ] Loading a real old-version world from disk was not tested (only fixer data)

Run the self-test: `server-port` in `run/server.properties` must be free; `rm -rf run/world`;
`JAVA_TOOL_OPTIONS="$JAVA_TOOL_OPTIONS -Dfd.selftest=true" ./gradlew runServer` and look for `[FD-TEST] RESULT: PASS`.

## NeoForge specifics
- Global loot modifiers: `data/farmersdelight/loot_modifiers/` (NeoForge's `minecraft:loot_modifiers` directory, all
  files load, no list file). `add_loot_*` use NeoForge's `add_table` with a single `"condition"` (26.4 format);
  `fd_modifiers` applies the Farmer's Delight modifiers from the datapack registry `farmersdelight:loot_modifiers`
  (`data/farmersdelight/farmersdelight/loot_modifiers/`).
- Biome modifiers: `data/farmersdelight/neoforge/biome_modifier/` (NeoForge registry `neoforge:biome_modifier`).
- Villager / wandering trader trades: data files under `data/farmersdelight/villager_trade/` with
  `"neoforge:conditions"` (`farmersdelight:farmer_trades_enabled` / `wandering_trader_trades_enabled`), appended to
  the vanilla `#minecraft:farmer/level_N` and `#minecraft:wandering_trader/common` villager_trade tags.
- Recipe book: the "all" tab is registered with `RegisterRecipeBookSearchCategoriesEvent`; the recipe book open state
  is stored under vanilla `RecipeBookType.FURNACE` (no custom RecipeBookType enum extension).
- Skillet item model type `farmersdelight:skillet` is registered on `ClientRegistries.ITEM_MODEL_TYPE`; the flip arm
  pose is a `HumanoidModel` mixin (not an enum-extended ArmPose).

## Known gaps
- JEI/EMI/REI not ported (no viewer API could be downloaded in the build sandbox)
- Registry aliases (old id `basket` -> `bamboo_basket`) not implemented, although NeoForge has `Registry#addAlias`
- Milk/hot cocoa remove one random effect (as upstream)
- CraftTweaker and Create/IE/Silent Gear integration recipes dropped
- Search `TODO(port)` / `TODO(verify)` in the source for item-level notes

## Layout
- `src/main/java` common and client code (client classes only loaded on the client dist); `compat/` = shims
- `client_shared` = classes needed by both sides
- `port/neoforge-src` upstream sources kept for reference while porting (safe to delete when done)
