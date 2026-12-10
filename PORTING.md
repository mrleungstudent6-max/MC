# Farmer's Delight – Fabric 26.4 port

Unofficial Fabric port of https://github.com/vectorwing/FarmersDelight (NeoForge 1.21.1, MIT).
Design notes: `docs/BLUEPRINT.md`. Data conversion scripts: `tools/convert_data/`, asset tools: `tools/`.

## Status (honest)
- [x] Builds with Fabric Loom 1.19 / Java 25 (`./gradlew build`)
- [x] Dedicated server self-test (`-Dfd.selftest=true`): 672 checks, 0 failures. Covers registries, lang keys, all cooking pot + cutting board recipes, loot, crops, worldgen, villager trades, village pools, all mixins (dispenser, backstab, knife knockback, nourishment, rope fence, pumpkin pie), the 3 datafix mixins (data passed through the real DataFixer), item transfer, recipe book server side
- [ ] **Client never launched** (no GPU in the build container): models, textures, GUI, recipe book UI, meal-slot "served on" tooltip, skillet renderer, arm pose, hide-break-progress, client mixins are compiled but visually UNVERIFIED
- [ ] Loading a real old-version world from disk was not tested (only fixer data)

## Known gaps
- JEI/EMI/REI not ported: all viewer Maven hosts are blocked in the build sandbox, see `docs/RECIPE_VIEWERS.md`
- Registry aliases (old save compatibility) have no 26.4 equivalent
- Milk/hot cocoa remove one random effect (as upstream)
- CraftTweaker and Create/IE/Silent Gear integration recipes dropped
- Search `TODO(verify)` in the source for item-level notes

## Layout
- `src/main/java` common code; `compat/` = small shims replacing NeoForge APIs (DeferredRegister, item handlers)
- `src/client` client-only code; `client_shared` = classes needed by both
- `port/neoforge-src` upstream sources kept for reference while porting (safe to delete when done)
