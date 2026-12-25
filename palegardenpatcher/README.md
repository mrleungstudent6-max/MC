# BMC Pale Garden Patcher – multi-version port

Port of [muon-rw/BMC-Pale-Garden-Patcher](https://github.com/muon-rw/BMC-Pale-Garden-Patcher) (MIT, by MuonR)
to the Minecraft versions and loaders upstream does not ship. It rewrites renamed mod ids while they are parsed.

| Minecraft | Fabric | Forge | NeoForge | Rules |
|---|---|---|---|---|
| 1.18.2, 1.19.2 | yes | yes | does not exist | upstream 1.20.1 |
| 1.20.1 | yes | upstream | yes | upstream 1.20.1 |
| 1.21.1 | yes | yes | upstream | upstream 1.21.1 |
| 1.21.11, 26.1.2, 26.2, 26.3, 26.4.1 | yes | yes | yes | upstream 1.21.1 |

## Layout

- `common/src/main` – remap tables (`Remapper`) and mixin plugin; `common/src/legacy` and `common/src/modern` – the mixin for up to 1.20.1 / from 1.21
- `loader/` – the per-loader mod lookup and metadata
- `versions/<minecraft>/<loader>.properties` – one build target each
- `dist/<minecraft>/` – built jars

## Build

Needs JDK 25. `./gradlew jar` builds everything, `./gradlew :1.20.1-fabric:jar` one target.
`tools/install-server.sh` installs a dedicated server for testing.

## Difference from upstream

From 1.21, ids read with `tryParse` (entities, for example) are remapped too; upstream only hooks `createUntrusted`.
