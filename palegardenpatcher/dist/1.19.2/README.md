# BMC Pale Garden Patcher 0.3.0 – Minecraft 1.19.2

| Loader | Jar | Tested on |
|---|---|---|
| Fabric | `bmcpalegardenpatcher-fabric-1.19.2-0.3.0_projectid-1902564.jar` | dedicated server, Fabric Loader 0.20.1, Java 17 |
| Forge | `bmcpalegardenpatcher-forge-1.19.2-0.3.0_projectid-1902564.jar` | dedicated server, Forge 43.5.2, Java 17 |

```
9baff600aeb8f5fdcd6a502431b6103296d2784e44abbde8780f0427269e283b  bmcpalegardenpatcher-fabric-1.19.2-0.3.0_projectid-1902564.jar
861299998f9f8dc2af740624a5a90d6b0610eaf8883462bae12f20afaea9a1ab  bmcpalegardenpatcher-forge-1.19.2-0.3.0_projectid-1902564.jar
```

## Results

Both servers reached `Done`, stopped cleanly, and logged no warning or error from this mod.
A throwaway probe mod (id `biomeswevegone`, version 2.5.0, not the real mod) parsed ids at mod initialisation:

| Input | Result | Fabric | Forge |
|---|---|---|---|
| `biomeswevegone:skyrise_vale` | `biomeswevegone:skyris_vale` | pass | pass |
| `dtkupd:pale_oak_log` | `palegarden:pale_log` | pass | pass |
| `palegarden:pale_log` | `vanillabackport:pale_oak_log` | pass | pass |
| `minecraft:stone` | unchanged | pass | pass |
| `stone` | `minecraft:stone` | pass | pass |

Each id went through `new ResourceLocation(String)` and `tryParse` (`method_12829` / `m_135820_`),
and on Forge also through its added static `parse`. Without the patcher, the same probe left the first three ids unchanged.

## Notes

- One step per parse, as upstream: `dtkupd:pale_oak_log` becomes `palegarden:pale_log`, and only a second parse
  would turn that into `vanillabackport:pale_oak_log`.
- `ResourceLocation.of(String, char)` is not remapped (checked on both loaders); the hook is on `ResourceLocation(String)`.

## Not tested

- The client, other loader versions, and other mods alongside this one.
- The real Pale Garden, VanillaBackport, DTKUPD and Biomes We've Gone mods, or upgrading an existing world.
- The remaining table entries, and the cases where `dtkupd` or `palegarden` is installed or `biomeswevegone` is not.
