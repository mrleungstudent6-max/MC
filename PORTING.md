# Farmer's Delight – Fabric 26.4 port (work in progress)

Unofficial Fabric port of https://github.com/vectorwing/FarmersDelight (NeoForge 1.21.1, MIT).

## Status
- [x] Fabric 26.4 template builds (Loom 1.19, Java 25, Gradle 9.8.2)
- [x] Assets + data (incl. generated data) copied from upstream
- [ ] Java source port (upstream copy kept in `port/neoforge-src/` until each class is ported)

## NeoForge-specific data that needs a Fabric replacement
| Data | Count | Plan |
|---|---|---|
| `data/farmersdelight/loot_modifiers/*` (global loot modifiers) | 14 | Replace with Fabric `LootTableEvents.MODIFY` |
| `neoforge:can_item_perform_ability` loot condition | 17 | Custom loot condition (tool ability checks) |
| `neoforge:loot_table_id` condition | 14 | Used by loot modifiers; goes away with them |
| `neoforge:compound` / `neoforge:difference` ingredients | 17 / 4 | Fabric ingredient API or custom ingredient types |
| `neoforge_data` in gleaming salad models | 4 | Remove (NeoForge model extension) |
| Integration recipes (Create / Immersive Engineering / Silent Gear) | 29 | Removed for now; re-add per mod's Fabric format |

## Code areas to port (from 100 files importing `net.neoforged.*`)
registries (DeferredRegister → Registry.register), events, item/fluid handlers & capabilities,
network payloads, data generators (→ Fabric datagen), creative tabs, loot functions/modifiers,
mixins (datafix mixins likely unnecessary), JEI/EMI integration (re-do for Fabric), CraftTweaker (dropped).
