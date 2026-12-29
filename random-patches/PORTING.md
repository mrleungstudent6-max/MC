# RandomPatches: how a version is ported

Upstream: https://github.com/TheRandomLabs/RandomPatches, branch `1.16-fabric` (Yarn names) and `1.16-forge`. This port uses Mojang names.

- `src/main/java`: shared by all versions (config, config screen, loader entries, `Compat`, `WindowTitle`). Only change it for real bugs, with a small diff that keeps other versions working.
- `versions/<mc>/java`: mixins and handlers of one version. A file with the same path as a shared one replaces it.
- `versions/<mc>/resources/randompatches.mixins.json`: list of the mixins of the version.
- `versions/<mc>/java/.../VersionFeatures.java`: options that do nothing in this version (hidden on the config screen).
- Both trees are preprocessed, see `common.gradle`: `//#if mc >= 12001 && forge`, `//#elif`, `//#else`, `//#endif`. Write `Identifier` and `GuiGraphicsExtractor`; they are renamed for old versions.

## Building

`JAVA_HOME` = JDK 25; JDK 17 and 21 must be installed too.
Fabric 1.18.2 - 1.21.11 `fabric-legacy`, Fabric 26.x `fabric`, Forge 1.18.2 - 1.20.1 `forge-legacy`, Forge 1.21.1+ `forge`, NeoForge 1.20.4+ `neoforge`:

    ./gradlew -p neoforge build -Pmc=26.4.1

Forge 1.20.4 needs ForgeGradle 6 and Gradle 8, run it with JDK 21: `./forge-1.20.4/gradlew -p forge-1.20.4 build`.

If Maven Central refuses requests, copy `tools/central-mirror.gradle` to `~/.gradle/init.d/`.

`-Pselftest` adds a self test which applies all mixins at startup and logs `SELFTEST mixin audit PASSED` or `FAILED`:
`runServer` / `runClient` with `-Pselftest`. Never put a jar built like this into `dist/`.

## Feature list (upstream mixin -> option)

| Feature | Upstream |
|---|---|
| Read / login / keep-alive timeouts | timeouts/* |
| Packet size limits | packetsizelimits/*, client/packetsizelimits/* |
| Player speed limits | ServerPlayNetworkHandlerPlayerSpeedLimitsMixin |
| Boat buoyancy, ejection delay, fall damage | BoatEntityMixin |
| Disable DataFixerUpper (off by default) | datafixerupper/*, FakeDataFixer |
| MC-2025, wet in cauldrons | EntityMixin |
| Breeding hearts | AnimalEntityMixin |
| Mobs crossing rails | LandPathNodeMakerMixin |
| Player head stacking | CompoundTagMixin |
| Duplicate entity UUIDs | ThreadedAnvilChunkStorageMixin, DuplicateEntityUUIDFixHandler |
| Recipe book with NBT / component items | InputSlotFillerMixin |
| Config reload command (operators only) | CommandManagerMixin |
| Water in cauldrons, end portal, villager robe, invisible player | client/* |
| Potion / enchanted book glint | PotionItemMixin, EnchantedBookItemMixin |
| Window title (`WindowTitle.get`) and icon | MinecraftClientMixin, RPWindowHandler |
| Experimental settings warning, framerate slider step | MinecraftClientMixin, OptionMixin |
| Bamboo rendering | BambooBlockMixin |
| Main menu after disconnecting | GameMenuScreenMixin, DisconnectHandler |
| Key bindings: secondary sprint, dismount, narrator, pause, GUI, debug, sprint while flying | client/keybindings/* |
| Contributor capes | client/contributorcapes/*, RPContributorCapeHandler |

If Minecraft already contains a fix, or the thing no longer exists, leave the patch out, add the option to `UNSUPPORTED` and say why in `versions/<mc>/NOTES.md`.
