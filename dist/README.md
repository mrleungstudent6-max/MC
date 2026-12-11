# Farmer's Delight — unofficial NeoForge 26.4 port

Install: put `farmersdelight-1.3.4+neoforge.26.4.jar` in your `mods` folder (NeoForge 26.4.0.2-beta, Minecraft 26.4, Java 25).
The Fabric build lives on branch `claude/fabric-26.4-port`.

Tested on a dedicated server only (`-Dfd.selftest=true`, 683 checks pass): registries, all cooking/cutting recipes,
recipe book placement, loot and biome modifiers, villager trades, crops, worldgen, mixins, datafixers, item transfer
through NeoForge item capabilities. See PORTING.md.
NOT tested in a real client (no GPU in the build environment): rendering, GUIs, recipe book UI, controls.
Unofficial; not affiliated with vectorwing.
