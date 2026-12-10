# Recipe viewer integration (JEI / EMI / REI): status

**Not ported.** No recipe viewer API could be downloaded from the build sandbox, so no
integration code was written (it could not have been compiled or checked).

## What was checked (2026-12-10)

Through the sandbox's HTTPS proxy, every recipe viewer host was refused at CONNECT
(`curl: (56) CONNECT tunnel failed, response 403`; the proxy reported `connect_rejected`,
meaning the session's network settings don't allow the host):

| Viewer | Host tried | URL | Result |
|---|---|---|---|
| EMI | maven.terraformersmc.com | `/releases/dev/emi/emi-fabric/maven-metadata.xml` | 403 blocked |
| REI | maven.shedaniel.me | `/me/shedaniel/RoughlyEnoughItems-fabric/maven-metadata.xml` | 403 blocked |
| JEI | maven.blamejared.com | `/mezz/jei/` | 403 blocked |
| JEI | modmaven.dev | `/mezz/jei/` | 403 blocked |
| any | api.modrinth.com | `/v2/project/emi/version` | 403 blocked |

Reachable for comparison: `maven.fabricmc.net` and `repo1.maven.org` (both 200). None of
these viewers publishes there. The local Gradle cache has no EMI/JEI/REI artifacts either.

Because the hosts are blocked, **we could not tell whether any of the three has a Fabric
build for Minecraft 26.4**. Neither availability nor version numbers were checked.

## Upstream reference (NeoForge 1.21.1)

`src/main/java/vectorwing/farmersdelight/integration/`:
- `jei/`: JEI 19.8.2.99 (`jei-1.21-common-api`). Categories: cooking pot, cutting board,
  decomposition (info-only, `DecompositionDummy`), plus `FDRecipes` / `FDRecipeTypes`.
- `emi/`: EMI 1.1.22+1.21.1. Recipes: `CookingPotEmiRecipe`, `CuttingEmiRecipe`,
  `DecompositionEmiRecipe`; `CookingPotEmiRecipeHandler` (recipe fill); workstations/categories.
- Skillet: no recipe viewer category upstream (it uses vanilla campfire recipes).

## To do it later

1. Allow one of the hosts above (EMI is the closest upstream match, and it has a Fabric artifact
   `dev.emi:emi-fabric:<ver>:api`). Then check that a 26.4 build exists.
2. Add the repo, and `compileOnly` the API jar (Loom 1.19 / 26.4 is unobfuscated, so there is
   no `modCompileOnly` remapping).
3. Put the plugin under `src/client/java/.../integration/emi`. Register it only through the
   viewer's own entrypoint key in `fabric.mod.json` (`"emi": [...]`, `"rei_client"`, `"jei_mod_plugin"`).
   That key is read only when the viewer is installed, so the game still starts without it.
4. Port the upstream EMI classes. Then confirm the server self-test still prints `[FD-TEST] RESULT: PASS`.
