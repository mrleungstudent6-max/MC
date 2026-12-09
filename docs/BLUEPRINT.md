# Farmer's Delight -> Fabric 26.4: Port Blueprint

Target: Minecraft 26.4 (unobfuscated Mojang names), Fabric Loader 0.20.1, Loom 1.19, Fabric API 0.169.3+26.4, Java 25.
Status when written: 138 Java files in `src/main/java`, `javac` reports **975 unique diagnostics** (Gradle prints each twice, 2048 lines total).

## Conventions in this document

- `NF:` = upstream NeoForge source, `port/neoforge-src/vectorwing/farmersdelight/...`
- `MC:` = decompiled 26.4 source, `/tmp/claude-0/s/207034667842/scratchpad/mcsrc/net/minecraft/...`
- `FAPI:` = Fabric API class, checked with `javap` against the jars in the Gradle cache
- **[V]** = checked against 26.4 sources or Fabric API bytecode. **[UNVERIFIED]** = not checked, so check it before relying on it.
- The `data/` and `assets/` paths are under `src/main/resources/`.

## 0. Changes since 1.21.1 that affect the whole port (read these first)

These come from the 26.4 sources. Several of them make the data JSON copied from upstream invalid:

| # | Change in 26.4 | Evidence [V] | Impact |
|---|---|---|---|
| 0.1 | Loot JSON format rewritten. Conditions use `"type"` instead of `"condition"`, and `conditions:[..]` became a single `condition`. `functions` became `modifier`. `block_state_property` became `match_block` with `blocks`/`state`. | `MC:world/level/storage/loot/predicates/LootItemConditionTypes.java`, vanilla `data/minecraft/loot_table/blocks/potatoes.json` | All 112 loot tables and 37 loot-modifier JSONs are invalid. |
| 0.2 | `Ingredient` is now only a `HolderSet<Item>`: `"minecraft:x"`, `"#tag"` or `["a","b"]`. The `{"item":..}` and `{"tag":..}` objects are gone. | `MC:world/item/crafting/Ingredient.java` (`CODEC = nonEmptyHolderSet`) | 302 of 304 recipe JSONs are invalid. |
| 0.3 | Recipe results use `ItemStackTemplate` instead of `ItemStack`. `RecipeSerializer` is a record `(MapCodec, StreamCodec)`. `Recipe` has no `getResultItem`, `getIngredients` or `canCraftInDimensions`. It now has `placementInfo()`, `recipeBookCategory()`, `display()`, `showNotification()` and `group()`. | `MC:world/item/crafting/Recipe.java`, `RecipeSerializer.java`, `ShapelessRecipe.java` | All FD recipe classes need rework. |
| 0.4 | Advancement `recipe_unlocked` now uses `"recipes"` (it was `"recipe"`). | vanilla `advancement/recipes/building_blocks/oak_planks.json` | 218 advancement JSONs are invalid. |
| 0.5 | Blocks have no codecs (`simpleCodec` and `codec()` were removed). | grep on `MC:world/level/block` | Delete every `CODEC` and `codec()` override (15 errors). |
| 0.6 | `SoundType` was replaced by the data-driven `BlockSoundSet` registry: `Properties.sound(ResourceKey<BlockSoundSet>)` with `BlockSoundSets.WOOD`. `SoundEvents.WOOD` and `SoundEvents.LANTERN` are `BlockSoundCollection<Optional<Holder<SoundEvent>>>`. | `MC:world/level/block/sounds/*`, `BlockBehaviour.Properties#sound` | 42 or more errors. |
| 0.7 | Dispenser behaviours are data-driven: `DataComponents.DISPENSE_BEHAVIOR`, `Registries.DISPENSE_BEHAVIOR` (JSON lists under `data/*/dispense_behavior/`), and `BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE` (MapCodecs). `DispenseItemBehavior` and `OptionalDispenseItemBehavior` are gone. | `MC:core/dispenser/*`, `DispenserBlock#getDispenseMethods` | `CuttingBoardDispenseBehavior` and `CuttingBoardDispenserMixin` need a redesign. |
| 0.8 | Composting and furnace fuel are item components: `DataComponents.COMPOSTABLE` and `COOKING_FUEL`. They are set with `Item.Properties.compostable(ResourceKey<ContextIntProvider>)` or `.cookingFuel(..)`, and the values live in the registry `context_int_provider`. | `MC:world/item/Item.java` lines 649 and 718, `ContextIntProviders.java` | Replaces the NeoForge data maps `compostables.json` and `furnace_fuels.json`. |
| 0.9 | Villager trades are data-driven: registries `villager_trade` and `trade_set`, plus tags such as `#minecraft:farmer/level_1`. | vanilla `data/minecraft/trade_set/farmer/level_1.json` | Replaces `VillagerTradesEvent` and `WandererTradesEvent`. |
| 0.10 | Signs are block models. The body comes from `blockstates/oak_sign.json` and `models/block/template_sign_rot_N`. The block-entity renderer only draws the text. Textures are 32x32 `textures/block/<wood>_sign.png`; upstream canvas textures are 64x32 `entity/signs/*`. | vanilla client jar, `MC:client/renderer/blockentity/StandingSignRenderer.java` | Canvas sign textures and models must be re-authored. `ModAtlases` (the `Sheets.SIGN_SHEET` material) is gone. |
| 0.11 | Soil checks are driven by tags: `BlockTags.SUPPORTS_CROPS`, `SUPPORTS_VEGETATION`, `SUPPORTS_BAMBOO` and so on. `MUSHROOM_GROW_BLOCK` became `OVERRIDES_MUSHROOM_LIGHT_REQUIREMENT`. | `MC:tags/BlockTags.java` lines 220-256, `CropBlock#mayPlaceOn` | Replaces NeoForge `canSustainPlant`, `isFertile` and `canBeHydrated`. |
| 0.12 | Tilling, stripping and flattening are a component (`core/component/BlockTransformer`). FAPI `BlockTransformerHelper.registerTilling(Block, Block)` and related methods exist. | FAPI `fabric-item-api-v1` | Replaces `getToolModifiedState(HOE_TILL)`. |
| 0.13 | Client registries are real registries: `BuiltInClientRegistries.BLOCK_ENTITY_RENDERER`, `ENTITY_RENDERER`, `MENU_SCREEN`, `PARTICLE_PROVIDER` and `SPECIAL_MODEL_RENDERER_TYPE`. Fabric delays freezing them (`fabric-registry-sync` `BuiltInRegistriesMixin.delayRegistryFreeze` targets `BuiltinRegistryBuilder`). | `MC:client/core/registries/*` | All client registration happens through these registries. |
| 0.14 | GUI rendering is extract-based: `GuiGraphicsExtractor` and `extractRenderState`. `GuiGraphics` is gone. | `MC:client/gui/GuiGraphicsExtractor.java`, `AbstractContainerScreen#extractRenderState` | `CookingPotScreen`, HUD overlays and tooltips must be rewritten. |
| 0.15 | Registry directories use only the registry path, with no namespace folder. `Registries.registryDirPath()` returns `identifier().getPath()`. | `MC:core/registries/Registries.java:348` | `fabric:biome_modifier` lives in `data/<ns>/biome_modifier/`. A custom registry `farmersdelight:loot_modifiers` would live in `data/<ns>/loot_modifiers/`. |
| 0.16 | Item model definitions (`assets/<ns>/items/*.json`) are required. FD has 0 of them. | vanilla `assets/minecraft/items/oak_sign.json` | Every item is invisible until these files exist. |

**Consequence:** the data and asset trees need a full re-generation, not just small edits. See section 7.

---

## 1. Global loot modifiers (37 JSON: 14 chest `add_loot_table` + 23 `add_item`/`replace_item`/`pastry_slicing`)

**(a) Upstream.** `NF:common/loot/modifier/{AddItemModifier,FDAddTableLootModifier,PastrySlicingModifier,ReplaceItemModifier}.java` and `NF:common/registry/ModLootModifiers.java`. The data is in `data/farmersdelight/loot_modifiers/*.json`, with a manifest at `data/neoforge/loot_modifiers/global_loot_modifiers.json`. The chest modifiers are gated by the `neoforge:loot_table_id` condition. The others are gated by conditions on the loot context (`match_tool` with the knives tag, `entity_properties`, `block_state_property` and so on).

**(b) Fabric 26.4 approach [V].**
- **Chest injection (14):** `LootTableEvents.MODIFY` (`Modify#modifyLootTable(ResourceKey<LootTable>, LootTable.Builder, LootTableSource, HolderLookup.Provider)`). A static `Map<ResourceKey<LootTable>, ResourceKey<LootTable>>` maps a vanilla chest table to its `farmersdelight:chests/fd_*` table. When the source `isBuiltin()` and `Configuration.GENERATE_FD_CHEST_LOOT` is on, add a pool containing `NestedLootTable.lootTableReference(fdKey)`. The JSON files and `neoforge:loot_table_id` are deleted.
- **Everything else (23):** keep the files data-driven. Register a reloadable dynamic registry with `DynamicRegistries.registerReloadable(ResourceKey<Registry<FDLootModifier>>, Codec)` [V] under the key `farmersdelight:loot_modifiers`. Section 0.15 means the existing folder `data/farmersdelight/loot_modifiers/` is reused as-is. Apply the modifiers in `LootTableEvents.MODIFY_DROPS` (`ModifyDrops#modifyLootTableDrops(Holder<LootTable>, LootContext, List<ItemStack>)`) [V]. That event wraps `LootTable#getRandomItemsRaw` (`fabric-loot-api-v3` `LootTableMixin.fabric$modifyDrops`), so it fires for every roll, which matches NeoForge GLM semantics. Vanilla ships `blocks/cake.json`, `blocks/pumpkin.json` and similar, so the tables exist [V].
- Codec: `LootItemCondition.DIRECT_CODEC.listOf().fieldOf("conditions")` plus a dispatch over `farmersdelight:add_item | replace_item | pastry_slicing` (a small internal `Map<String, MapCodec>`; it does not need a registry).

**(c) Sketch.**
```java
public sealed interface FDLootModifier permits AddItem, ReplaceItem, PastrySlicing {
  ResourceKey<Registry<FDLootModifier>> KEY = ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath(MODID, "loot_modifiers"));
  Codec<FDLootModifier> CODEC = Codec.STRING.dispatch("type", FDLootModifier::typeId, TYPES::get);
  List<LootItemCondition> conditions();
  void apply(List<ItemStack> loot, LootContext ctx);
}
// init
DynamicRegistries.registerReloadable(FDLootModifier.KEY, FDLootModifier.CODEC);
LootTableEvents.MODIFY_DROPS.register((table, ctx, drops) -> {
  ctx.getLevel().getServer().reloadableRegistries().lookup()   // ReloadableServerRegistries.Holder#lookup() [V]
     .lookup(FDLootModifier.KEY).ifPresent(reg -> reg.listElements().forEach(h -> {
        FDLootModifier m = h.value();
        if (m.conditions().stream().allMatch(c -> c.test(ctx))) m.apply(drops, ctx);
     }));
});
LootTableEvents.MODIFY.register((key, b, src, regs) -> {
  ResourceKey<LootTable> fd = CHEST_INJECTS.get(key);
  if (fd != null && src.isBuiltin() && Configuration.GENERATE_FD_CHEST_LOOT.get())
    b.withPool(LootPool.lootPool().add(NestedLootTable.lootTableReference(fd)));
});
```

**(d) Risks.**
- The JSON bodies must be converted to the 26.4 loot-condition format (section 0.1).
- `ReloadableServerRegistries.Holder#lookup()` returns `HolderLookup.Provider` [V]. That a Fabric reloadable registry is reachable through it is **[UNVERIFIED]**. The fallback is to cache the registry in `ServerLifecycleEvents.END_DATA_PACK_RELOAD` and `SERVER_STARTED`.
- Alternative: hard-code each modifier as a `LootTableEvents.MODIFY` pool on the specific vanilla table (straw on `blocks/wheat`, and so on). That is simpler, but `replace_item` (pumpkin to slices) and `pastry_slicing` need the drop list, so `MODIFY_DROPS` is still needed for those 6.

**(e) Files.** `NF:common/loot/modifier/*`, `NF:common/registry/ModLootModifiers.java`, `NF:common/registry/ModChestLootTables.java`, `NF:data/LootModifiers.java`, `data/farmersdelight/loot_modifiers/*`, `data/neoforge/loot_modifiers/*`.

## 2. `neoforge:can_item_perform_ability`, `neoforge:loot_table_id`, ItemAbilities

**(a) Upstream.** 17 uses in 10 block loot tables, all with `ability: shears_harvest` (wild crops, sandy shrub, mushroom colonies; generated by `NF:data/loot/FDBlockLoot.java`). 105 cutting recipes use `{"type":"farmersdelight:item_ability","action":...}`: `knife_dig` 47, `axe_strip` 21, `axe_dig` 2, `shovel_dig` 2, and some unchanged. See `NF:common/crafting/ingredient/ItemAbilityIngredient.java`. `KnifeItem#canPerformAction` returns `{SHEARS_CARVE, SWORD_DIG, KNIFE_DIG, KNIFE_HARVEST}`. `ItemUtils.isValidTool(stack, ability, fallbackTag)`. `RichSoilBlock#getToolModifiedState(HOE_TILL)`. `AbstractStoveBlock` uses `canPerformAction(SHOVEL_DIG)`.

**(b) Approach.** Replace every ability check with an item tag. 26.4 has no equivalent concept [V], and tags are data-pack friendly.

| Ability | Replacement tag [V where noted] |
|---|---|
| `shears_harvest`, `shears_dig` | `#c:tools/shear` (shipped in `fabric-convention-tags-v2`) [V] |
| `knife_dig`, `knife_harvest` | `#farmersdelight:tools/knives` (exists) and `#c:tools/knife` (exists in our data) |
| `axe_strip`, `axe_dig` | `#minecraft:axes` [V] |
| `shovel_dig` | `#minecraft:shovels` [V] |
| `hoe_till` (rich soil) | `BlockTransformerHelper.registerTilling(ModBlocks.RICH_SOIL, ModBlocks.RICH_SOIL_FARMLAND)` [V]. The upstream "air above" check is handled by vanilla hoe logic **[UNVERIFIED]**. |

- **Loot tables:** `{"type":"minecraft:match_tool","predicate":{"items":"#c:tools/shear"}}`. No custom condition is needed. `loot_table_id` disappears together with the loot-modifier JSON (section 1).
- **Recipes:** `"tool": "#minecraft:axes"` and similar. The upstream form was a list of an ability plus a tag, which collapses to the tag. Optional, for third-party packs only: keep a Fabric `CustomIngredient` with the id `farmersdelight:item_ability` that maps `action` to a tag. `CustomIngredientSerializer.register(..)`, the JSON key is `"fabric:type"` [V via class strings].
- `ItemUtils.isValidTool(stack, ability, tag)` becomes `stack.is(tag)`. `KnifeItem` loses `canPerformAction`.

**(c) Sketch.**
```java
public record ItemAbilityIngredient(String action) implements CustomIngredient { // optional compat
  static final Map<String, TagKey<Item>> MAP = Map.of("knife_dig", ModTags.KNIVES, "axe_strip", ItemTags.AXES, ...);
  public boolean test(ItemStack s) { return s.is(MAP.get(action)); }
  public Stream<Holder<Item>> items() { return BuiltInRegistries.ITEM.getTagOrEmpty(MAP.get(action)).stream()...; }
  public boolean requiresTesting() { return false; }
}
```

**(d) Risks.** Mods whose knives are not tagged `c:tools/knife` will not work on the cutting board. This is acceptable because Fabric mods conventionally tag their tools.

**(e) Files.** `NF:common/item/KnifeItem.java`, `common/utility/ItemUtils.java`, `common/block/{RichSoilBlock,MushroomColonyBlock,AbstractStoveBlock}.java`, `common/crafting/ingredient/ItemAbilityIngredient.java`, `common/registry/ModIngredientTypes.java`, the 10 loot tables and the 105 cutting recipes.

## 3. Item exposure to hoppers and pipes (capabilities)

**(a) Upstream.** `registerCapabilities(RegisterCapabilitiesEvent)` in 4 block entities:
- `CabinetBlockEntity`: `new InvWrapper(be)`.
- `BasketBlockEntity`: `BasketInvWrapper`.
- `CuttingBoardBlockEntity`: `be.getInventory()`.
- `CookingPotBlockEntity`: `inputHandler` from UP, `outputHandler` from other sides, through `CookingPotItemHandler`. That class restricts slots 0-5 to the top, slot 7 (container) to the sides for insert, and slot 8 (meal) to the sides for extract.

**(b) Fabric 26.4 [V].** 26.4 has no vanilla `ResourceHandler` or `ItemResource` (grep in MC finds none). Use **`fabric-transfer-api-v1` 8.0.40**:
- `ItemStorage.SIDED`, which is a `BlockApiLookup<Storage<ItemVariant>, Direction>`, with `registerForBlockEntity(BiFunction<BE, Direction, Storage>, BlockEntityType)`.
- `ContainerStorage.of(Container, Direction)` (renamed from `InventoryStorage`), `SingleStackStorage`, `CombinedStorage`, `FilteringStorage.insertOnlyOf/extractOnlyOf`, and `Transaction`.
- Fabric patches the hopper (`HopperBlockEntityMixin`) and wraps any `Container` block entity automatically (`BaseContainerBlockEntityMixin`). **Cabinet and Basket therefore need nothing**, as long as they stay `Container`/`RandomizableContainerBlockEntity`.

**(c) Sketch.**
```java
ItemStorage.SIDED.registerForBlockEntity((pot, dir) -> pot.storageFor(dir), ModBlockEntityTypes.COOKING_POT.get());
ItemStorage.SIDED.registerForBlockEntity((cb, dir) -> cb.storage(), ModBlockEntityTypes.CUTTING_BOARD.get());
// CookingPotBlockEntity
private final List<SingleSlotStorage<ItemVariant>> slots = IntStream.range(0, 9).mapToObj(SlotStorage::new).toList();
Storage<ItemVariant> storageFor(@Nullable Direction d) {
  if (d == null || d == Direction.UP) return new CombinedStorage<>(slots.subList(0, 6));
  return new CombinedStorage<>(List.of(FilteringStorage.insertOnlyOf(slots.get(7)), FilteringStorage.extractOnlyOf(slots.get(8))));
}
final class SlotStorage extends SingleStackStorage { // backed by ItemStackHandler slot i
  protected ItemStack getStack() { return inventory.getStackInSlot(i); }
  protected void setStack(ItemStack s) { inventory.setStackInSlot(i, s); }
  protected boolean canInsert(ItemVariant v) { return inventory.isItemValid(i, v.toStack()); }
  protected void onFinalCommit() { setChanged(); }
}
```

**How `compat/items` should evolve.** Keep `IItemHandler`, `IItemHandlerModifiable`, `ItemStackHandler` and `RecipeWrapper` as **internal** inventory types; they are cheap and the ported logic depends on them. Then:
1. `ItemStackHandler`: replace `serializeNBT`/`deserializeNBT(Provider, CompoundTag)` with `save(ValueOutput)` and `load(ValueInput)` using `ItemStack.OPTIONAL_CODEC` [V].
2. Add `compat/items/SlotStorage.java` (above) plus a `HandlerStorage.of(IItemHandler)` adapter that returns a `SlottedStorage<ItemVariant>`.
3. Remove `InvWrapper` (Fabric wraps containers itself) and `SlotItemHandler` if the menu moves to a vanilla `Slot` over a `Container` view. Otherwise keep `SlotItemHandler`.
4. `RecipeWrapper` implements `RecipeInput` (`getItem(int)`, `size()`) for `CookingPotRecipe`.

**(d) Risks.** `SnapshotParticipant` rollback semantics: `onFinalCommit` must mark the block entity dirty, and the cooking-pot meal slot must reject insertion. The alternative is to make `CookingPotBlockEntity` implement `WorldlyContainer` (vanilla) so Fabric wraps it with sided rules for free. That is less code, but the 9-slot handler semantics would have to be re-expressed as `canPlaceItemThroughFace` and `canTakeItemThroughFace`.

**(e) Files.** `common/block/entity/{Cabinet,Basket,CuttingBoard,CookingPot}BlockEntity.java`, `common/block/entity/inventory/*`, `compat/items/*`.

## 4. NeoForge events to Fabric

From `grep @SubscribeEvent` in `NF:`:

| Upstream (file) | Fabric 26.4 [V] | Notes |
|---|---|---|
| `PlayerInteractEvent.RightClickBlock` (`CuttingBoardBlock.onSneakPlaceTool`, `KnifeItem.onCakeInteraction`) | `UseBlockCallback.EVENT` `(Player, Level, InteractionHand, BlockHitResult) -> InteractionResult` | Return `PASS` to continue, or `SUCCESS` to cancel. |
| `PlayerInteractEvent.EntityInteract` (`DogFoodItem`, `HorseFeedItem`) | `UseEntityCallback.EVENT` `(Player, Level, Hand, Entity, EntityHitResult)` | Simpler option: override `Item#interactLivingEntity` [V]; upstream uses the event only to bypass the entity's own `mobInteract`. |
| `LivingIncomingDamageEvent` (`BackstabbingEnchantment`, modifies the amount) | **None.** `ServerLivingEntityEvents.ALLOW_DAMAGE` can only cancel. | **Mixin:** `@ModifyVariable(method="hurtServer", at=@At("HEAD"), argsOnly=true) float damage` on `LivingEntity#hurtServer(ServerLevel, DamageSource, float)` [V line 1176]. |
| `LivingKnockBackEvent` (`KnifeItem`, strength -0.1) | **None.** | **Mixin:** `@ModifyVariable(method="knockback(DDDLnet/minecraft/world/damagesource/DamageSource;FZ)V", at=@At("HEAD"), argsOnly=true, ordinal=0) double power`. The 26.4 signature now carries the `DamageSource` [V line 1664], so use `source.getEntity()` instead of `getKillCredit()`. |
| `LivingDamageEvent.Pre` (`SkilletItem` attack sound) | `ServerLivingEntityEvents.AFTER_DAMAGE` `(LivingEntity, DamageSource, float, float, boolean)` | Or play the sound in `Item#postHurtEnemy` [V], which is cleaner. |
| `LivingEntityUseItemEvent.Finish` (`CommonEvents.handleVanillaSoupEffects`) | `DefaultItemComponentEvents.MODIFY`: rebuild vanilla soups' `DataComponents.CONSUMABLE` with an extra `ApplyStatusEffectsConsumeEffect` [V] | Data-driven and needs no event. Gated by config at init. |
| `ModifyDefaultComponentsEvent` (`CommonModBusEvents`: stackable soups, rabbit stew food) | `DefaultItemComponentEvents.MODIFY` `ctx.modify(Item, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 16))` [V] | Config must be loaded before `onInitialize` registers this. |
| `VillagerTradesEvent`, `WandererTradesEvent` (`VillagerEvents`) | **Data:** `data/farmersdelight/villager_trade/farmer/1/onion_emerald.json` and similar, plus tag appends to `data/minecraft/tags/villager_trade/farmer/level_1.json` and `wandering_trader/common.json` [V format] | Config gating: `fabric:load_conditions` on each `villager_trade` entry (dynamic registry entries support conditions through `RegistryLoadTaskPendingRegistrationMixin` [V class exists]), with tag entries `{"id":..,"required":false}`. |
| `RegisterCapabilitiesEvent` (4 block entities) | `ItemStorage.SIDED.registerForBlockEntity` (section 3) | |
| `RegisterPayloadHandlersEvent` (`ModNetworking`) | `PayloadTypeRegistry` plus `ServerPlayNetworking` and `ClientPlayNetworking` (section 6) | |
| `ServerAboutToStartEvent` (`VillageStructures`) | `ServerLifecycleEvents.SERVER_STARTING` [V] | Plus a `StructureTemplatePool` accessor mixin (section 9). |
| `FMLCommonSetupEvent` (`CommonSetup`: compost, dispenser, flammability) | Direct calls in `onInitialize`: `FlammableBlockRegistry.getDefaultInstance().add(block, burn, spread)` [V class], `LandPathTypeRegistry` [V class] | Compost and fuel move to components (section 0.8). |
| `GatherDataEvent` | `DataGeneratorEntrypoint` (section 7) | |
| Client: `FMLClientSetupEvent` (`ItemProperties.register`) | Item model JSON `minecraft:condition` with property `minecraft:has_component` (component `farmersdelight:skillet_ingredient`) [V property exists] | |
| `RegisterClientExtensionsEvent` (Skillet BEWLR and arm pose) | `SpecialModelRenderer` plus an arm-pose mixin (section 10) | |
| `RegisterRecipeBookCategoriesEvent` | Section 5 | |
| `RegisterClientTooltipComponentFactoriesEvent` | `ClientTooltipComponentCallback.EVENT` [V] | |
| `RegisterGuiLayersEvent` (`HUDOverlays`) | `HudElementRegistry.attachElementAfter(VanillaHudElements.FOOD_BAR / HEALTH_BAR, id, HudElement)` [V] | `HudElement#extractRenderState(GuiGraphicsExtractor)`. |
| `EntityRenderersEvent.RegisterRenderers` | `EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ..)` and `BlockEntityRenderers.register((WritableRegistry) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, ..)` (access-widened by Fabric) [V] | |
| `RegisterMenuScreensEvent` | `MenuScreens.register((WritableRegistry) BuiltInClientRegistries.MENU_SCREEN, type, CookingPotScreen::new)` [V AW] | |
| `RegisterParticleProvidersEvent` | `ParticleProviderRegistry.getInstance().register(type, PendingParticleProvider)` [V] | |
| `ClientTickEvent.Pre` (`KeybindEvents`, skillet flip) | `ClientTickEvents.START_CLIENT_TICK` [V] | |
| `ItemTooltipEvent` (`TooltipEvents`) | `ItemTooltipCallback.EVENT` `(ItemStack, Item.TooltipContext, TooltipFlag, List<Component>)` [V] | |
| `CommonHooks.canCropGrow` / `fireCropGrowPost` (5 crops) | Drop them: treat as `true` and no-op | No Fabric equivalent; harmless. |
| `EventHooks.canEntityGrief` (`BuddingBushBlock`) | `level.getGameRules().get(GameRules.MOB_GRIEFING)` **[UNVERIFIED constant name]**. `GameRules#get(GameRule<T>)` [V]. | |
| `EventHooks.onEffectRemoved` and `EffectCures.MILK` (`MilkBottleItem`, `HotCocoaItem`) | Remove one random (harmful) effect directly. `ServerMobEffectEvents.ALLOW_EARLY_REMOVE` exists [V] but is not needed. | 26.4 has no "cures". |
| `IShearable` (`SandyShrubBlock`) | Drop it, or handle in `useItemOn` with `#c:tools/shear`. | |
| `FarmlandWaterManager` (`RichSoilFarmlandBlock`) | Drop it; use the vanilla nearby-water scan copied from `FarmlandBlock`. | |
| `canSustainPlant`, `isFertile`, `canBeHydrated` | Tags (section 0.11): add rich soil and rich farmland to `supports_crops`, `supports_vegetation`, `supports_stem_crops` and similar. | |
| `getFlammability` / `getFireSpreadSpeed` overrides | `FlammableBlockRegistry` | |
| `getBlockPathType` (stove) | `LandPathTypeRegistry` [V class]. `PathType.DAMAGE_FIRE` is now `PathType.FIRE` [V]. | |

Mixins to re-target from upstream `farmersdelight.mixins.json`: `CampfireBaleMixin`, `HideBlockBreakProgressMixin` (client), `KeepRichSoil{Giant,}TreeMixin`, `KeepRichSoilUntrampledMixin`, `NourishmentAlwaysEatMixin`, `PlacePumpkinPieMixin`, `RopeFenceConnectionMixin`, `VillagersTargetRichSoilMixin`, `CanvasSignEditScreenMixin` (client). Drop the 3 `datafix/*` mixins (no 1.20 worlds to upgrade) and `CuttingBoardDispenserMixin` (section 0.7). Add `LivingEntityDamageMixin` (backstab and knife knockback), `StructureTemplatePoolAccessor`, `ClientRecipeBookMixin` (section 5) and `HumanoidModelSkilletMixin` (section 10).

## 5. Ingredients, recipe types and serializers, recipe book

**(a) Upstream.**
- `NF:common/crafting/{CookingPotRecipe,CuttingBoardRecipe,DoughRecipe,FoodServingRecipe}.java`, `ingredient/{ItemAbilityIngredient,ChanceResult}.java`, `condition/VanillaCrateEnabledCondition.java`.
- `ModRecipeTypes`, `ModRecipeSerializers`, `ModIngredientTypes`, `ModConditionCodecs`.
- Recipe book: `client/recipebook/{CookingPotRecipeBookTab,RecipeCategories}.java`, `client/gui/CookingPotRecipeBookComponent.java`, and `EnumParameters` plus `META-INF/enumextensions.json`, which extend `RecipeBookType` with `FARMERSDELIGHT_COOKING` and the client `RecipeBookCategories` with 4 entries.
- JSON uses `neoforge:compound` (17 occurrences: 120 item children, 8 tag children), `neoforge:difference` (4: base `#c:foods/vegetable` minus `melon_slice`) and `neoforge:conditions` (3 crate recipes and their 3 advancements).

**(b) Approach [V].**
- **Compound with only items:** a vanilla list `["minecraft:a", "minecraft:b"]`.
- **Compound containing tags:** `{"fabric:type":"fabric:any","ingredients":[..]}`. Difference: `{"fabric:type":"fabric:difference","base":"#c:foods/vegetable","subtracted":"minecraft:melon_slice"}`. Both come from `DefaultCustomIngredients.any/difference` in `fabric-recipe-api-v1`; the ids were read from class strings.
- **Recipe conditions:** `"fabric:load_conditions":[{"condition":"farmersdelight:vanilla_crates_enabled"}]` (`ResourceConditions.CONDITIONS_KEY`, codec key `condition`) [V]. Register with `ResourceConditions.register(ResourceConditionType.create(id, MapCodec.unit(INSTANCE)))` [V].
- **Recipe types:** `Registry.register(BuiltInRegistries.RECIPE_TYPE, id, new RecipeType<CookingPotRecipe>(){})`. Serializers: `new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC)` (it is a record) [V]. The `SimpleCraftingRecipeSerializer` (Dough, FoodServing) becomes `new RecipeSerializer<>(MapCodec.unit(..)/CraftingBookInfo codec, StreamCodec)`, modelled on `RepairItemRecipe.SERIALIZER` [V].
- **`CookingPotRecipe`:** result field `ItemStackTemplate.CODEC.fieldOf("result")` and container `ItemStackTemplate.CODEC.optionalFieldOf("container")`. Ingredients `Ingredient.CODEC.listOf(1, 6)`; `Ingredient.LIST_CODEC_NONEMPTY` and `Ingredient.EMPTY` are gone [V]. Matching: replace `RecipeMatcher.findMatches` with `StackedItemContents` (`accountSimpleStack` for each input slot, then `canCraft(this, null)`) [V], where `placementInfo()` is `PlacementInfo.create(ingredients)`. `assemble(input)` takes no `HolderLookup.Provider` [V].
- **`CuttingBoardRecipe`:** `"tool"` is an `Ingredient` (a tag string after conversion, see section 2). `ChanceResult` is `ItemStackTemplate` plus `float chance`. The sound is `SoundEvent.CODEC` / `Holder<SoundEvent>`; `getHolder` became `Registry#get(ResourceKey)` [V].
- **Lookup:** `serverLevel.recipeAccess().getRecipeFor(type, input, level, hint)` (`ServerLevel#recipeAccess()` returns `RecipeManager`) [V]. Recipes are not synced to the client in 26.4. Client-side UI (recipe book, JEI) needs `fabric-recipe-api-v1` `RecipeSynchronization`/`SynchronizedRecipes` [V classes] or the display system.
- **Recipe book (26.4):**
  - `RecipeBookCategory` is a registry. Register `farmersdelight:cooking_meals`, `cooking_drinks` and `cooking_misc` in `BuiltInRegistries.RECIPE_BOOK_CATEGORY` [V]. `CookingPotRecipe#recipeBookCategory()` maps from `CookingPotRecipeBookTab`.
  - `RecipeBookMenu` is non-generic, with abstract methods `handlePlacement(...)`, `fillCraftSlotsStackedContents(StackedItemContents)` and `getRecipeBookType()` [V].
  - `RecipeBookType` is still a 4-value **enum** [V] and Fabric API has no enum extension. Return `RecipeBookType.FURNACE` as a deliberate shortcut: the open/filter state is then shared with the furnace.
  - Client tabs use `RecipeBookComponent.TabInfo(Item icon, RecipeBookCategory)` [V]. The "search" tab needs an `ExtendedRecipeBookCategory` (a plain non-sealed interface [V]) implemented by a FD enum. However, `ClientRecipeBook` only populates `SearchRecipeBookCategory.values()` [V line 65], and `RecipeBookComponent` treats `instanceof SearchRecipeBookCategory` specially [V lines 326 and 351], so a `ClientRecipeBookMixin` (TAIL of `rebuildCollections`) must add the FD search collection.
  - Recipes also need `display()` returning a `RecipeDisplay` (a custom `RecipeDisplay.Type` in `BuiltInRegistries.RECIPE_DISPLAY`) for the book to show them.
  - **Recommendation:** ship without the recipe book first (`Configuration.ENABLE_COOKING_POT_RECIPE_BOOK` defaults to false; the screen hides the button), and add it as a follow-up milestone.

**(c) Sketch.**
```java
public static final RecipeSerializer<CookingPotRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
static final MapCodec<CookingPotRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
  Codec.STRING.optionalFieldOf("group", "").forGetter(CookingPotRecipe::group),
  CookingPotRecipeBookTab.CODEC.optionalFieldOf("recipe_book_tab", MISC).forGetter(r -> r.tab),
  Ingredient.CODEC.listOf(1, 6).fieldOf("ingredients").forGetter(r -> r.inputs),
  ItemStackTemplate.CODEC.fieldOf("result").forGetter(r -> r.output),
  ItemStackTemplate.CODEC.optionalFieldOf("container").forGetter(r -> r.container),
  Codec.FLOAT.optionalFieldOf("experience", 0f).forGetter(r -> r.xp),
  Codec.INT.optionalFieldOf("cookingtime", 200).forGetter(r -> r.time)).apply(i, CookingPotRecipe::new));
public boolean matches(RecipeWrapper in, Level l) {
  StackedItemContents sc = new StackedItemContents(); int n = 0;
  for (int s = 0; s < 6; s++) { ItemStack st = in.getItem(s); if (!st.isEmpty()) { n++; sc.accountSimpleStack(st); } }
  return n == inputs.size() && sc.canCraft(this, null);
}
```

**(d) Risks.** `StackedItemContents.canCraft` uses `placementInfo()`. Ingredients that are `CustomIngredient`s with `requiresTesting()` should still work through the Fabric mixin into `Ingredient` **[UNVERIFIED for StackedItemContents]**. The fallback is a manual bipartite matcher of about 30 lines. Recipe-book work is the riskiest UI item; keep it optional.

**(e) Files.** `common/crafting/**`, `common/registry/{ModRecipeTypes,ModRecipeSerializers,ModIngredientTypes,ModConditionCodecs}.java`, `common/EnumParameters.java` (delete), `common/block/entity/container/CookingPotMenu.java`, `client/recipebook/*`, `client/gui/CookingPotRecipeBookComponent.java`, `data/farmersdelight/recipe/**`.

## 6. Network payloads

**(a) Upstream.** `NF:common/network/ModNetworking.java` (`registrar("1")`). `payload/RichSoilBoostParticlesPayload(BlockPos)` is S2C and sent with `PacketDistributor.sendToPlayersTrackingChunk` from `RichSoilBlock`. `payload/FlipSkilletPayload()` is C2S and sent with `PacketDistributor.sendToServer` from `client/event/KeybindEvents`.

**(b) Fabric [V].** `CustomPacketPayload` and `CustomPacketPayload.Type<T>(Identifier)` are unchanged (`MC:network/protocol/common/custom/CustomPacketPayload.java`):
- `PayloadTypeRegistry.clientboundPlay().register(TYPE, STREAM_CODEC)` and `PayloadTypeRegistry.serverboundPlay().register(..)`, both in **common** init.
- `ServerPlayNetworking.registerGlobalReceiver(TYPE, (payload, ctx) -> ...)`, where `ctx.player()` and `ctx.server()` exist.
- `ClientPlayNetworking.registerGlobalReceiver(TYPE, (payload, ctx) -> ...)` in the client entrypoint; `ctx.client()` and `ctx.player()` exist.
- Sending: `ClientPlayNetworking.send(payload)`, `ServerPlayNetworking.send(ServerPlayer, payload)`, and `PlayerLookup.tracking(ServerLevel, BlockPos)` to get the tracking players.

**(c) Sketch.**
```java
// common
PayloadTypeRegistry.clientboundPlay().register(RichSoilBoostParticlesPayload.TYPE, RichSoilBoostParticlesPayload.STREAM_CODEC);
PayloadTypeRegistry.serverboundPlay().register(FlipSkilletPayload.TYPE, FlipSkilletPayload.STREAM_CODEC);
ServerPlayNetworking.registerGlobalReceiver(FlipSkilletPayload.TYPE, (p, ctx) -> {
  ItemStack s = ctx.player().getUseItem();
  if (s.getItem() instanceof SkilletItem) s.set(ModDataComponents.SKILLET_FLIP_TIMESTAMP.get(), ctx.player().level().getGameTime());
});
// RichSoilBlock (server)
for (ServerPlayer p : PlayerLookup.tracking(serverLevel, plantPos)) ServerPlayNetworking.send(p, new RichSoilBoostParticlesPayload(plantPos));
// client entrypoint
ClientPlayNetworking.registerGlobalReceiver(RichSoilBoostParticlesPayload.TYPE, (p, ctx) -> BoneMealItem.addGrowthParticles(ctx.client().level, p.pos(), 15));
```

**(d) Risks.** The handlers already run on the main thread in Fabric 0.169 **[UNVERIFIED]**; wrap them in `ctx.client().execute(..)` if not. Replace `ResourceLocation` with `Identifier` in the payload classes.

**(e) Files.** `common/network/**`, `client/event/KeybindEvents.java`, `common/block/RichSoilBlock.java`.

## 7. Data generation: regenerate or maintain by hand

**Facts:**
- Upstream datagen is about 30 classes and 4,682 lines (`NF:data/**`).
- The copied JSON is in the 1.21.1 format, and section 0 shows these are invalid in 26.4: **all 112 loot tables, 302 of 304 recipes, 218 advancements, the 37 loot-modifier files and the 2 data maps**.
- The 187 items have no `assets/*/items/*.json` model definitions.
- Canvas signs need new block models and blockstates.
- Tags, damage types, the enchantment, worldgen and structure NBT are probably fine **[UNVERIFIED per file; validate at load]**.
- `fabric-data-generation-api-v1` 28.0.14 provides `FabricRecipeProvider`, `FabricBlockLootSubProvider`, `FabricEntityLootSubProvider`, `SimpleFabricLootTableSubProvider`, `FabricAdvancementProvider`, `FabricTagsProvider`, `FabricDynamicRegistryProvider`, `FabricCodecDataProvider`, `FabricLanguageProvider`, and client `FabricModelProvider` and `FabricSoundsProvider` [V].

**Recommendation: a hybrid, with datagen for everything whose format changed.**
1. **Port to Fabric datagen** (new source set `src/datagen`, Loom `fabricApi { configureDataGeneration { client = true } }` **[UNVERIFIED DSL in Loom 1.19]**):
   - recipes: `CookingPotRecipeBuilder`, `CuttingBoardRecipeBuilder`, `CookingRecipes`, `CuttingRecipes`, `CraftingRecipes`, `SmeltingRecipes`
   - block and chest loot: `FDBlockLoot`, `FDChestLoot`
   - advancements: `FDAdvancementGenerator`
   - item model definitions and models, including signs: `FabricModelProvider` replacing `ItemModels` and `BlockStates`
   - worldgen: `FabricDynamicRegistryProvider` for `WildCropGeneration` and the biome modifiers
   - `context_int_provider` entries for fuel
   - Vanilla providers emit the correct 26.4 format by construction, which removes a whole class of silent data bugs.
2. **Keep as static resources, maintained by hand:** tags (with the renames in section 0.11 applied), lang, sounds.json, textures, particles, the damage type, the enchantment, `weapon_attributes`, structure NBT, and the 23 loot-modifier JSONs (section 1; converted once by hand or script, since there is no vanilla provider for them).
3. **Do not port:** `ExistingFileHelper` checks, NeoForge `DataMapProvider`, `GlobalLootModifierProvider`, `SoundDefinitionsProvider` (keep `sounds.json`), and `data/tools/StructureUpdater`.

**Effort:**
- Datagen port: about 3-4 developer-days. Builders and providers come to about 2,500 lines that need API updates; models and blockstates about 1 day.
- Pure hand or scripted conversion: about 2-3 days for loot, recipes and advancements, with weaker guarantees, and it must be redone for every format change. About 1 day more for the 187 item definitions.
- Datagen also gives regression safety for future Minecraft bumps.

**Interim measure** until datagen lands: a throwaway Python script (outside the repo) that does the mechanical recipe conversion (`{"item":x}` to `"x"`, `{"tag":t}` to `"#t"`, compound/difference to Fabric types, `neoforge:conditions` to `fabric:load_conditions`), so that recipe classes can be tested in-game early.

## 8. Config: a minimal file-backed loader

**State.** `common/Configuration.java` has 24 `Value<T>` holders with keys copied from upstream ModConfigSpec (`NF:common/Configuration.java`, COMMON and CLIENT specs).

**Design (Gson only; Gson ships with Minecraft):**
- Each `Value` carries `category`, `comment`, `side` (COMMON or CLIENT) and an optional range (`Double` min and max). `Configuration.ALL` is a `List<Value<?>>` built in a static init.
- Files: `FabricLoader.getInstance().getConfigDir().resolve("farmersdelight-common.json")` and `farmersdelight-client.json` (client values loaded only in the client entrypoint).
- `ConfigLoader.load(Side)`:
  1. Read the file. If it is missing or malformed, log a warning and keep the defaults.
  2. For each value of that side, look up `obj.getAsJsonObject(category).get(key)` and decode it by the type of the default (Boolean, Double, String, List<String>), clamping ranges.
  3. Write back the full tree with defaults and a `"_comment"` sibling per key, so new keys appear after an upgrade.
- Load timing: the **first line** of `FarmersDelight.onInitialize()` (common), because `DefaultItemComponentEvents`, resource conditions and the loot or village hooks read config at registration. The client loader goes in `FarmersDelightClient.onInitializeClient()`.
- No live reload and no sync. Common values that affect gameplay on a dedicated server (for example `RICH_SOIL_BOOST_CHANCE`) are read server-side only, so no sync is needed. Values that are needed at data-load time (crates, trades, chest loot) are read in the resource-condition and loot callbacks, which also run server-side.
- Optional later: a Mod Menu config screen (a third-party dependency, so it is out of scope).

```java
public final class ConfigLoader {
  public static void load(Path file, List<Configuration.Value<?>> values) {
    JsonObject root = Files.exists(file) ? JsonParser.parseString(Files.readString(file)).getAsJsonObject() : new JsonObject();
    for (var v : values) {
      JsonObject cat = root.has(v.category) ? root.getAsJsonObject(v.category) : new JsonObject();
      if (cat.has(v.key)) v.decode(cat.get(v.key)); // type-directed, clamps
      cat.add(v.key, v.encode()); cat.addProperty("_" + v.key, v.comment); root.add(v.category, cat);
    }
    Files.writeString(file, new GsonBuilder().setPrettyPrinting().create().toJson(root));
  }
}
```

## 9. World generation

**(a) Upstream.**
- `NF:common/registry/ModBiomeModifiers.java` defines a custom `add_features_by_filter` codec (allowed and denied biomes, min and max temperature, features, step) in `world/modifier/AddFeaturesByFilterBiomeModifier.java`. 9 JSONs live in `data/farmersdelight/neoforge/biome_modifier/`.
- `ModBiomeFeatures` holds `WildCropFeature` and `WildRiceFeature`. `ModPlacementModifiers` holds `world/filter/BiomeTagFilter`. `WildCropGeneration` holds the configured and placed feature keys (JSON in `data/farmersdelight/worldgen`).
- `VillageStructures` adds compost-pile pieces to `minecraft:village/*/houses` and adds `RuleProcessor`s to the `minecraft:farm_*` processor lists on `ServerAboutToStartEvent`.
- Chest loot is injected by GLM (section 1).

**(b) Fabric [V].**
- **Biome modifiers.** Fabric 0.169 has **data-driven biome modifiers**: `net.fabricmc.fabric.api.biome.v1.data.BiomeModifier` (`codec()`, `getPhase()`, `matches(BiomeSelectionContext)`, `modify(BiomeSelectionContext, BiomeModificationContext)`), `BiomeModifiers.REGISTRY_KEY` (`fabric:biome_modifier`), `BiomeModifiers.registerType(Identifier, MapCodec)` and a built-in `add_features` type with fields `biomes`, `features` and `step` (from class strings).
  - Port `AddFeaturesByFilterBiomeModifier` to implement the Fabric interface, register it with `BiomeModifiers.registerType(id("add_features_by_filter"), CODEC)`, and keep the JSON bodies unchanged.
  - **Move** the files from `data/farmersdelight/neoforge/biome_modifier/` to `data/farmersdelight/biome_modifier/` (section 0.15).
  - `matches` checks allowed/denied membership and `ctx.getBiome().getBaseTemperature()` (**[UNVERIFIED accessor names on BiomeSelectionContext]**).
  - `modify` calls `ctx.getGenerationSettings().addFeature(step, key)` **[UNVERIFIED]**.
  - Fallback with no data: `BiomeModifications.addFeature(Predicate<BiomeSelectionContext>, GenerationStep.Decoration, ResourceKey<PlacedFeature>)` [V] with `BiomeSelectors.tag(..)` [V].
- **Feature and placement-modifier registration:** `Registry.register(BuiltInRegistries.FEATURE, ..)` and `BuiltInRegistries.PLACEMENT_MODIFIER_TYPE` (`Registries.PLACEMENT_MODIFIER_TYPE` = `MapCodec<? extends PlacementModifier>`) [V].
- **Village houses and farms:** `ServerLifecycleEvents.SERVER_STARTING`. Pools come from `server.registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL)` [V `RegistryAccess#lookupOrThrow`]. `StructureTemplatePool.rawTemplates` and `.templates` are now `private final` [V], so add `@Mixin(StructureTemplatePool.class) interface StructureTemplatePoolAccessor { @Accessor List<Pair<..>> getRawTemplates(); @Mutable @Accessor void setRawTemplates(List<..>); @Accessor ObjectArrayList<StructurePoolElement> getTemplates(); }`. Use `SinglePoolElement.single(String, Holder<StructureProcessorList>)` [V] for the piece. Processor lists need a similar accessor on `StructureProcessorList.list` **[UNVERIFIED field mutability]**.
  - Data-only alternative for the compost heaps: override `minecraft:worldgen/template_pool/village/*/houses.json`. This conflicts with other mods, so it is not recommended.
- **Chest loot:** section 1.

**(c) Sketch.**
```java
public record AddFeaturesByFilter(HolderSet<Biome> allowed, Optional<HolderSet<Biome>> denied, Optional<Float> minT, Optional<Float> maxT,
    HolderSet<PlacedFeature> features, GenerationStep.Decoration step) implements net.fabricmc.fabric.api.biome.v1.data.BiomeModifier {
  public ModificationPhase getPhase() { return ModificationPhase.ADDITIONS; }
  public boolean matches(BiomeSelectionContext c) { var b = c.getBiomeRegistryEntry(); /* allowed && !denied && temp range */ }
  public void modify(BiomeSelectionContext s, BiomeModificationContext m) { features.forEach(f -> m.getGenerationSettings().addFeature(step, f.unwrapKey().orElseThrow())); }
}
```

**(d) Risks.** `BiomeSelectionContext` and `BiomeModificationContext` member names are not verified. Run `javap` on them before coding. Note that `fabric-biome-api-v1` 20.x also has `setAttributes` (the environment-attribute system).

**(e) Files.** `common/world/**`, `common/registry/{ModBiomeFeatures,ModBiomeModifiers,ModPlacementModifiers}.java`, `data/farmersdelight/neoforge/biome_modifier/*`, `data/farmersdelight/worldgen/**`.

## 10. Client side

| Area | Upstream | Fabric 26.4 |
|---|---|---|
| Entrypoint | `client/event/ClientSetupEvents` | `src/client/java/.../FarmersDelightClient` (already exists) |
| BE renderers (stove, cutting board, skillet, 2 canvas signs) | `client/renderer/*` (`BlockEntityRenderer.render(PoseStack, MultiBufferSource...)`) | 26.4 renderers are render-state based: `createRenderState()`, `extractRenderState(be, state, partialTicks, cameraPos, crumbling)` and a submit method [V `StandingSignRenderer`]. Rewrite each renderer. Register with `BlockEntityRenderers.register((WritableRegistry) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, type, Ctor::new)` [V, AW'd]. |
| Entity renderer (rotten tomato) | `ThrownItemRenderer::new` | `EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, type, ThrownItemRenderer::new)` [V AW] |
| Menu screen | `RegisterMenuScreensEvent` | `MenuScreens.register((WritableRegistry) BuiltInClientRegistries.MENU_SCREEN, ..)`. `CookingPotScreen` is rewritten against `GuiGraphicsExtractor`, `extractRenderState` and `extractLabels` [V]. |
| Menu type | `IMenuTypeExtension.create` | `new ExtendedMenuType<>(factory, BlockPos.STREAM_CODEC)` plus `ExtendedMenuProvider` [V] |
| Particles | `RegisterParticleProvidersEvent` | Common: `FabricParticleTypes.simple()` [V] (`SimpleParticleType(boolean)` is protected). Client: `ParticleProviderRegistry.getInstance().register(type, sprites -> new Factory(sprites))` [V]. Particle classes are rewritten against the 26.4 particle API **[UNVERIFIED details]**. |
| Atlases (`ModAtlases`) | `Material(Sheets.SIGN_SHEET, ...)` | **Delete.** Signs are block models (section 0.10). Author `models/block/canvas_sign_rot_{0..3}.json` (parent `minecraft:block/template_sign_rot_N`), wall and hanging variants per dye, and blockstates mirroring `minecraft:oak_sign.json`. **Repaint textures** from 64x32 to the 32x32 `block/` layout. `AtlasRegistry.register(AtlasConfig)` [V] exists if a custom atlas is ever needed. |
| Sign edit screens | `client/gui/{Canvas,HangingCanvas}SignEditScreen` and the `CanvasSignEditScreenMixin` on `LocalPlayer#openTextEdit` | Vanilla `SignEditScreen` now blits `textures/gui/signs/<wood>.png` [V]. Subclass it and override the texture; keep the mixin on `LocalPlayer.openTextEdit` (re-verify the signature). |
| Sign text renderer | `CanvasSignRenderer` | Extend `StandingSignRenderer` and `HangingSignRenderer` (text only) and override the text color for dark-background canvases (`Configuration.CANVAS_SIGN_DARK_BACKGROUND_LIST`). |
| Skillet item | BEWLR `SkilletItemRenderer` and `IClientItemExtensions#getArmPose` | Item model `assets/farmersdelight/items/skillet.json` using `minecraft:condition` / `minecraft:has_component` (cooking variant). If an ingredient must render on the pan, add a `SpecialModelRenderer` registered in `BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE` [V registry]. |
| Arm pose (`EnumProxy` `FARMERSDELIGHT_SKILLET_FLIP`, `IArmPoseTransformer`) | `enumextensions.json` | Fabric has no enum extension. Use a mixin: `@Inject(method="poseRightArm"/"poseLeftArm", at=@At("TAIL"))` in `HumanoidModel` [V private methods at line 331], reading a flag stored on the render state through `FabricRenderState#setData(RenderStateDataKey, ..)` [V], set in a mixin on `AvatarRenderer.extractRenderState` **[UNVERIFIED method name]**. |
| Recipe book enum proxies | `RecipeBookCategories` (client enum) | Gone. Use the registry plus `TabInfo` (section 5). |
| Tooltips | `TooltipEvents` (`ItemTooltipEvent`), `CookingPotTooltip` | `ItemTooltipCallback.EVENT` and `ClientTooltipComponentCallback.EVENT` [V]. Items override `appendHoverText(ItemStack, TooltipContext, TooltipDisplay, Consumer<Component>, TooltipFlag)` [V]. |
| HUD (`HUDOverlays`: nourishment and comfort) | `RegisterGuiLayersEvent` | `HudElementRegistry.attachElementAfter(VanillaHudElements.FOOD_BAR, id, elem)` and `HEALTH_BAR` [V]. Port the drawing to `GuiGraphicsExtractor`. |
| Keybind (skillet flip) | `KeybindEvents` | `ClientTickEvents.START_CLIENT_TICK` and `ClientPlayNetworking.send` [V]. It uses the vanilla `options.keyUse`; no new key mapping is needed. |
| Block render layers (cutout crops, etc.) | upstream JSON `render_type` | 26.4 uses `ChunkSectionLayerHelper` (Fabric `fabric-renderer-api`) or model JSON. **[UNVERIFIED]**; check how vanilla marks cutout in 26.4 models. |
| Item model definitions | none (1.21.1) | **Required:** `assets/farmersdelight/items/<id>.json` for all items (datagen, section 7). |
| `HideBlockBreakProgressMixin` | client mixin | Re-target it. Block-breaking rendering moved to `ModelFeatureRenderer.CrumblingOverlay` [V type seen]. |

## 11. JEI, EMI and REI on Fabric 26.4

What could be verified (via `git ls-remote` and raw GitHub; the Maven hosts `maven.blamejared.com`, `maven.terraformersmc.com`, `maven.shedaniel.me` and `api.modrinth.com` are **blocked** in this environment):
- **JEI:** branch `26.4` exists in `mezz/JustEnoughItems`, with modules `Common`, `Fabric`, `NeoForge` and so on, `fabricApiVersion=0.169.2+26.4` and `specificationVersion=32.2.0`. The published artifact is **[UNVERIFIED]**; the expected coordinates are `mezz.jei:jei-26.4-fabric:32.2.x` (repo `https://maven.blamejared.com`).
- **REI:** the newest branch is `26.3` (`fabric_api=0.161.0+26.3`). **No 26.4 branch** at the time of checking.
- **EMI:** no branch newer than `1.21`. **No 26.4 build found.**

**Plan.**
1. A `compileOnly` dependency on the JEI Fabric API jar, behind `fabric.mod.json` `"suggests": {"jei": "*"}`, and an entrypoint `"jei_mod_plugin": ["vectorwing.farmersdelight.integration.jei.JEIPlugin"]`. The entrypoint key is **[UNVERIFIED for JEI 32.x]**.
2. Port the 7 upstream JEI files: `FDRecipeTypes`, `FDRecipes`, `JEIPlugin`, `category/{Cooking,Cutting,Decomposition}RecipeCategory`, `resource/DecompositionDummy`. On 26.4, JEI reads recipes from the server-synced recipe map or its own sync, so confirm how `IRecipeManager` sees FD recipe types.
3. EMI: postpone. Keep `integration/emi` in `port/` until an EMI 26.4 build exists.
4. **Drop:** CraftTweaker (`integration/crafttweaker/**`, 9 files; no Fabric 26.4 target), and the 29 Create, Immersive Engineering and Silent Gear integration recipes (already removed).

## 12. 1.21.1 to 26.4 API cheat-sheet (from the current compile errors)

All replacements below are verified against `MC:` and `FAPI:` unless marked otherwise.

| # | Error pattern (count) | 26.4 replacement |
|---|---|---|
| 1 | `updateShape(BlockState, Direction, BlockState, LevelAccessor, BlockPos, BlockPos)` (16 sites) | `updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction dir, BlockPos neighbourPos, BlockState neighbourState, RandomSource random)`. Schedule ticks with `ticks.scheduleTick(..)`. |
| 2 | `onRemove(state, level, pos, newState, moving)` (7) | `affectNeighborsAfterRemoval(BlockState, ServerLevel, BlockPos, boolean)`. Dropping block-entity contents goes in `BlockEntity#preRemoveSideEffects(BlockPos, BlockState)` (`Containers.dropContents`). |
| 3 | `neighborChanged(.., Block, BlockPos, boolean)` | `neighborChanged(BlockState, Level, BlockPos, Block, @Nullable Orientation, boolean)` |
| 4 | `entityInside(state, level, pos, entity)` | `+ InsideBlockEffectApplier, boolean isPrecise` |
| 5 | `fallOn(Level, BlockState, BlockPos, Entity, float)`; `updateEntityAfterFallOn` | `fallOn(.., double fallDistance)`. `updateEntityAfterFallOn` is gone **[UNVERIFIED replacement]**; check `Block#updateEntityMovementAfterFallOn` or `SlimeBlock`. |
| 6 | `getAnalogOutputSignal(state, level, pos)` (7) | `+ Direction direction` |
| 7 | `getCloneItemStack(LevelReader, BlockPos, BlockState)` | `getCloneItemStack(LevelReader, BlockPos, BlockState, boolean includeData)` |
| 8 | `getOcclusionShape(state, level, pos)`, `propagatesSkylightDown(state, level, pos)` | `getOcclusionShape(BlockState)`, `propagatesSkylightDown(BlockState)` |
| 9 | `isValidBonemealTarget`, `isBonemealSuccess`, `performBonemeal` (7 each) | Add a trailing `BonemealSource source` (`INTERACTION` or `MOB`). `performBonemeal(ServerLevel, RandomSource, BlockPos, BlockState, BonemealSource)`. |
| 10 | `useItemOn` returning `ItemInteractionResult` | Returns `InteractionResult`. `PASS_TO_DEFAULT_BLOCK_INTERACTION` becomes `InteractionResult.TRY_WITH_EMPTY_HAND`; `ItemInteractionResult.sidedSuccess(c)` becomes `InteractionResult.SUCCESS`. |
| 11 | `InteractionResult.sidedSuccess(..)` (12), `InteractionResultHolder` (26) | `InteractionResult.SUCCESS` (or `SUCCESS_SERVER`, `CONSUME`). `Item#use` returns `InteractionResult`; to swap the held stack use `InteractionResult.SUCCESS.heldItemTransformedTo(stack)`. |
| 12 | `playerDestroy(Level, Player, ..)`, "Level cannot be converted to ServerLevel" (12) | `playerDestroy(ServerLevel, ServerPlayer, BlockPos, BlockState, @Nullable BlockEntity, ItemStack)`. NeoForge `onDestroyedByPlayer` becomes `playerWillDestroy`. |
| 13 | `CODEC = simpleCodec(..)`, `codec()` overrides (15) | Delete them; blocks have no codec in 26.4. |
| 14 | `SoundType.X`, `.sound(SoundType.WOOD)` (42+) | `.sound(BlockSoundSets.WOOD)` (`world.level.block.sounds.BlockSoundSets`). Runtime: `state.getSounds(level)` returns `BlockSoundSet` with `.breakSound()` as `Optional<Holder<SoundEvent>>`. |
| 15 | `SoundEvents.LANTERN_PLACE`, `WOOD_BREAK` | `SoundEvents.LANTERN.placeSound().orElseThrow()` and `SoundEvents.WOOD.breakSound().orElseThrow()` (a `Holder<SoundEvent>`). `Level#playSound` has `Holder` overloads. |
| 16 | `Properties.lootFrom(Supplier<Block>)` (68) | `.overrideLootTable(otherBlock.getLootTable())` (`Optional<ResourceKey<LootTable>>`). The other block must already be constructed. |
| 17 | `FoodProperties.Builder.effect(..)`, `.fast()`, `.effects()`, `PossibleEffect` (80+) | `FoodProperties` is `(nutrition, saturation, canAlwaysEat)`. Effects move to `Consumable.builder().consumeSeconds(0.8f).onConsume(new ApplyStatusEffectsConsumeEffect(MobEffectInstance, float prob)).build()`. Item: `new Item.Properties().food(food, consumable)`. Reading: `stack.get(DataComponents.CONSUMABLE).onConsumeEffects()` **[UNVERIFIED accessor name]**. Suggested approach: `FoodValues` holds `record FoodDef(FoodProperties food, Consumable consumable)`. |
| 18 | `stack.getFoodProperties(entity)` | `stack.get(DataComponents.FOOD)` |
| 19 | `UseAnim` | `ItemUseAnimation`, through `getUseAnimation(ItemStack)` or `Consumable.builder().animation(..)` |
| 20 | `Tier`, `Tiers.IRON`, `TieredItem`, `DiggerItem` (32) | `ToolMaterial` (`ToolMaterial.IRON`, `new ToolMaterial(TagKey<Block> incorrect, durability, speed, attackBonus, enchantability, TagKey<Item> repair)`). Tools are plain `Item`s configured with `Properties.tool(material, TagKey<Block> minesEfficiently, dmg, speed, disableBlockingSecs)` or `.sword(..)` and similar. `instanceof TieredItem` becomes `stack.has(DataComponents.TOOL)` or `DataComponents.WEAPON`. |
| 21 | `SignItem` (34) | `new StandingAndWallBlockItem(standing, wall, Direction.DOWN, props.signText())` (that is how vanilla builds `Items.OAK_SIGN`). Hanging signs use `HangingSignItem`. |
| 22 | `ItemNameBlockItem` (10) | `BlockItem` with `Properties.useItemDescriptionPrefix()` |
| 23 | `FarmBlock`, `MOISTURE` | `FarmlandBlock`, `FarmlandBlock.MOISTURE`; `pushEntitiesUp` is a static on `Block` **[UNVERIFIED]** |
| 24 | `getCraftingRemainingItem()` / `hasCraftingRemainingItem()` (32) | `Item#getCraftingRemainder()` returns a `@Nullable ItemStackTemplate`, and `FabricItem#getCraftingRemainder(ItemStack)` exists. Use `ItemStackTemplate#create()` to get a stack. Set it with `Properties.craftRemainder(Item)`. Bowl-returning food uses `Properties.usingConvertsTo(Items.BOWL)` (`USE_REMAINDER`). |
| 25 | `displayClientMessage(c, true/false)` (18) | `player.sendOverlayMessage(c)` or `player.sendSystemMessage(c)` |
| 26 | `LivingEntity.getSlotForHand(hand)` (10) | `hand.asEquipmentSlot()`, or `stack.hurtAndBreak(1, entity, hand)` (overload exists) |
| 27 | `getCommandSenderWorld()` | `level()` |
| 28 | `Level#random` (14) | `level.getRandom()` (the field is protected) |
| 29 | `getMinBuildHeight()`, `getMaxBuildHeight()` | `getMinY()`, `getMaxY()` |
| 30 | `level.isAreaLoaded(pos, r)` | `level.hasChunksAt(pos.offset(-r,-r,-r), pos.offset(r,r,r))` |
| 31 | `level.blockUpdated(pos, block)` | `level.updateNeighborsAt(pos, block, null)` |
| 32 | `Direction#getNormal()` | `getUnitVec3i()` |
| 33 | `Mth.clamp(int, int, int)` (10), `Mth.color(r, g, b)` | `Math.clamp(..)` (Java 21+), `ARGB.colorFromFloat(1f, r, g, b)` |
| 34 | `saveAdditional(CompoundTag, Provider)` / `loadAdditional(..)` (26) | `saveAdditional(ValueOutput)` / `loadAdditional(ValueInput)`. `out.putInt`, `out.store("Inv", codec, v)`, `in.getIntOr("k", 0)`, `in.read("k", codec)`, `in.child("k")`. `ContainerHelper.saveAllItems(ValueOutput, list)` / `loadAllItems(ValueInput, list)`. |
| 35 | `ItemStack.save(provider)`, `parseOptional`, `saveOptional` | `out.store("Skillet", ItemStack.OPTIONAL_CODEC, stack)`, `in.read("Skillet", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY)` |
| 36 | `CompoundTag.getInt/getCompound/getString` returning `Optional` (16), `contains(k, type)`, `getAllKeys()` | `getIntOr(k, 0)`, `getCompoundOrEmpty(k)` **[UNVERIFIED name]**, `contains(k)`, `keySet()`. Prefer `ValueInput` instead. |
| 37 | `Component.Serializer.fromJson(..)` (custom name) | `in.read("CustomName", ComponentSerialization.CODEC)` **[UNVERIFIED class name]** |
| 38 | `getUpdateTag(HolderLookup.Provider)` | `getUpdateTag(HolderGetter.Provider)` (`HolderLookup.Provider extends HolderGetter.Provider`) |
| 39 | `applyImplicitComponents(BlockEntity.DataComponentInput)` | `applyImplicitComponents(DataComponentGetter)`, `collectImplicitComponents(DataComponentMap.Builder)`, `removeComponentsFromTag(ValueOutput)` |
| 40 | `level.getRecipeManager()` | `((ServerLevel) level).recipeAccess()` (`RecipeManager`); on the client it is `RecipeAccess` and has no lookup |
| 41 | `Recipe#assemble(input, provider)`, `getResultItem`, `canCraftInDimensions`, `getIngredients`, `getSerializer` (4 each) | Section 5: `assemble(input)`, `placementInfo()`, `recipeBookCategory()` |
| 42 | `SimpleCraftingRecipeSerializer` (10) | `new RecipeSerializer<>(MapCodec, StreamCodec)` (record) |
| 43 | `Ingredient.EMPTY`, `LIST_CODEC_NONEMPTY`, `ItemStack.STRICT_CODEC` | `Optional<Ingredient>`, `Ingredient.CODEC.listOf(1, n)`, `ItemStackTemplate.CODEC` |
| 44 | `RecipeBookMenu<I, R>` generic, `fillCraftSlotsStackedContents(StackedContents)`, `getResultSlotIndex`/`getGridWidth`/... | `RecipeBookMenu` is non-generic: `handlePlacement`, `fillCraftSlotsStackedContents(StackedItemContents)`, `getRecipeBookType()`. Delete the grid methods. |
| 45 | `RecipeBookCategories` (client enum) and `EnumProxy` (36) | `BuiltInRegistries.RECIPE_BOOK_CATEGORY` (`world.item.crafting.RecipeBookCategory`) (section 5) |
| 46 | `MobEffects.MOVEMENT_SPEED/DAMAGE_BOOST/DAMAGE_RESISTANCE/JUMP/CONFUSION/DIG_SLOWDOWN` | `SPEED/STRENGTH/RESISTANCE/JUMP_BOOST/NAUSEA/MINING_FATIGUE` |
| 47 | `EntityType#is(TagKey)` | `entity.is(TagKey<EntityType<?>>)` (on `Entity`) |
| 48 | Moved classes | `animal.Wolf` to `animal.wolf.Wolf`; `animal.horse.AbstractHorse` to `animal.equine.AbstractHorse`; `projectile.ThrowableItemProjectile` to `projectile.throwableitemprojectile.ThrowableItemProjectile`; `advancements.CriteriaTriggers` to `advancements.triggers.CriteriaTriggers`; `world.level.GameRules` to `world.level.gamerules.GameRules` (`RULE_NATURALREGENERATION` becomes `NATURAL_HEALTH_REGENERATION`, read with `rules.get(rule)`) |
| 49 | `DispenseItemBehavior`, `OptionalDispenseItemBehavior`, `DispenserBlock.DISPENSER_REGISTRY` | Section 0.7: implement `DispenseBehavior#execute(BlockSource, ItemStack) -> DispenseResult` with a `MAP_CODEC` registered in `BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE`. Ship `data/farmersdelight/dispense_behavior/cutting_board_tool.json` as `[{"type":"farmersdelight:cutting_board"}, ..then vanilla default..]`. Attach it with `DefaultItemComponentEvents.MODIFY` (`builder.set(DISPENSE_BEHAVIOR, ...)`) **[UNVERIFIED: the delayed holder needs registry context; may need `Item.Properties.dispensed(key)` only for FD items]**. |
| 50 | `SimpleParticleType(boolean)` protected, `ItemParticleOption(type, ItemStack)` | `FabricParticleTypes.simple()`; `new ItemParticleOption(type, item)` or `(type, ItemStackTemplate)` |
| 51 | `DataComponent` calls with `DeferredHolder` (`getOrDefault/set/remove/has`) (24) | Pass `.get()`: `stack.getOrDefault(ModDataComponents.MEAL.get(), ..)` |
| 52 | `player.drop(stack, false)` | `drop(ItemStack, boolean, Prediction)` (`net.minecraft.util.Prediction`) **[UNVERIFIED constant names]**, or `player.getInventory().placeItemBackInInventory(stack)` |
| 53 | `Fluids.WATER.getSource(false)` | `Fluids.WATER.getSource()` (no argument) |
| 54 | `BlockTags.create(Identifier)` (6) | `TagKey.create(Registries.BLOCK, id)` (and likewise for `ItemTags`) |
| 55 | `BuiltInRegistries.X.get(id)` returning `Optional<Reference>` | `getValue(id)` or `get(id).map(Holder::value)` |
| 56 | `registryAccess().registry(key)` | `lookup(key)` or `lookupOrThrow(key)` |
| 57 | `javax.annotation.Nonnull/Nullable/ParametersAreNonnullByDefault` (30) | `org.jspecify.annotations.NonNull/Nullable`. Delete `package-info` `@ParametersAreNonnullByDefault`, or use `@NullMarked`. |
| 58 | `appendHoverText(stack, ctx, List<Component>, flag)` (5) | `appendHoverText(ItemStack, TooltipContext, TooltipDisplay, Consumer<Component>, TooltipFlag)` |
| 59 | `hurtEnemy` returning `boolean` | `void hurtEnemy(..)` and `postHurtEnemy(..)` |
| 60 | `isPrimaryItemFor`/`supportsEnchantment`/`getEnchantmentValue`/`isValidRepairItem`/`shouldCauseReequipAnimation`/`canPerformAction`/`getBurnTime` (NeoForge `IItemExtension`) | Item tags (`#minecraft:enchantable/*`, `sweeping`), `Properties.enchantable(n)`, `.repairable(tag)`, `FabricItem#allowComponentsUpdateAnimation`, tags (section 2), `.cookingFuel(key)` |
| 61 | NeoForge block extensions `getFlammability`, `getFireSpreadSpeed`, `canSustainPlant`, `isFertile`, `canBeHydrated`, `getToolModifiedState`, `getBlockPathType` | Section 4 table |
| 62 | `Item.Properties` without an id | Already handled by `ItemPropertiesIdMixin` and `BlockPropertiesIdMixin` together with `PendingIds`. Keep them. |

**Sed-able (safe, mechanical; run on `src/main/java` only):**
```bash
F=$(grep -rl . src/main/java --include=*.java)
sed -i -E \
 -e 's/MobEffects\.MOVEMENT_SPEED/MobEffects.SPEED/g; s/MobEffects\.DAMAGE_BOOST/MobEffects.STRENGTH/g' \
 -e 's/MobEffects\.DAMAGE_RESISTANCE/MobEffects.RESISTANCE/g; s/MobEffects\.JUMP\b/MobEffects.JUMP_BOOST/g' \
 -e 's/MobEffects\.CONFUSION/MobEffects.NAUSEA/g; s/MobEffects\.DIG_SLOWDOWN/MobEffects.MINING_FATIGUE/g' \
 -e 's/InteractionResult\.sidedSuccess\([^()]*(\([^()]*\))?[^()]*\)/InteractionResult.SUCCESS/g' \
 -e 's/ItemInteractionResult\.PASS_TO_DEFAULT_BLOCK_INTERACTION/InteractionResult.TRY_WITH_EMPTY_HAND/g; s/\bItemInteractionResult\b/InteractionResult/g' \
 -e 's/getMinBuildHeight\(\)/getMinY()/g; s/getMaxBuildHeight\(\)/getMaxY()/g; s/\.getNormal\(\)/.getUnitVec3i()/g' \
 -e 's/getCommandSenderWorld\(\)/level()/g; s/\.getAllKeys\(\)/.keySet()/g; s/Mth\.clamp\(/Math.clamp(/g' \
 -e 's/\bFarmBlock\b/FarmlandBlock/g; s/\bUseAnim\b/ItemUseAnimation/g' \
 -e 's/net\.minecraft\.world\.item\.UseAnim;/net.minecraft.world.item.ItemUseAnimation;/' \
 -e 's/net\.minecraft\.world\.entity\.animal\.Wolf;/net.minecraft.world.entity.animal.wolf.Wolf;/' \
 -e 's/net\.minecraft\.world\.entity\.animal\.horse\.AbstractHorse;/net.minecraft.world.entity.animal.equine.AbstractHorse;/' \
 -e 's/net\.minecraft\.world\.entity\.projectile\.ThrowableItemProjectile;/net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;/' \
 -e 's/net\.minecraft\.advancements\.CriteriaTriggers;/net.minecraft.advancements.triggers.CriteriaTriggers;/' \
 -e 's/net\.minecraft\.world\.level\.GameRules;/net.minecraft.world.level.gamerules.GameRules;/' \
 -e 's/javax\.annotation\.Nonnull/org.jspecify.annotations.NonNull/; s/@Nonnull/@NonNull/g' \
 -e 's/javax\.annotation\.Nullable/org.jspecify.annotations.Nullable/' \
 -e 's/\.displayClientMessage\((.*), true\);/.sendOverlayMessage(\1);/; s/\.displayClientMessage\((.*), false\);/.sendSystemMessage(\1);/' \
 -e 's/LivingEntity\.getSlotForHand\(([a-zA-Z]+)\)/\1.asEquipmentSlot()/g' \
 -e 's/Fluids\.WATER\.getSource\(false\)/Fluids.WATER.getSource()/g' \
 $F
# Data components: wrap DeferredHolder with .get() when used as a component key (review the diff):
perl -0pi -e 's/\b(ModDataComponents\.[A-Z_]+)(?!\.get\(\)|\w)/$1.get()/g' $(grep -rl ModDataComponents src/main/java)
```
These are **not** sed-safe and must be done by hand: `updateShape`, `onRemove`, save/load, food/consumable, tools, recipes, `SoundType`, `lootFrom`, `SignItem`, `InteractionResultHolder` (return-value semantics).

## 13. Work breakdown (6 parallel workstreams with disjoint file sets)

**Phase 0: scaffold (serial, about 0.5 day, one agent; must finish first).**
- In `FarmersDelight.onInitialize()` and `FarmersDelightClient`, call `ConfigLoader.load()` first, then `BlocksInit.init()`, `ItemsInit.init()`, `BlockEntitiesInit.init()`, `CraftingInit.init()`, `WorldInit.init()`, `EventsInit.init()` and `ClientInit.init()`. Create each `*Init` as an empty class in its owner's package.
- Fix the shared contracts:
  - `DeferredHolder#get()` stays.
  - `compat/items` API: owned by WS-B; the signatures listed in section 3 are frozen.
  - `Configuration.Value` gains `category`, `comment` and `side`.
- Run the sed block from section 12.
- Add to the mixin JSON: `LivingEntityDamageMixin`, `StructureTemplatePoolAccessor` and the client mixins as empty stubs, so later edits do not conflict.

| WS | Owns (exclusive write set) | Scope | Depends on | Definition of done |
|---|---|---|---|---|
| **A: Blocks** | `common/block/*.java` (not `entity/`), `common/block/state/**`, `common/BlockShapes.java`, `common/registry/ModBlocks.java`, `common/utility/ShapeUtils.java`, `data/minecraft/tags/block/**`, `data/farmersdelight/tags/block/**` | Cheat-sheet rows 1-16 and 21-23, BlockSoundSets, tag-based soil (section 0.11), tilling (`BlockTransformerHelper`), `FlammableBlockRegistry`, removal of `CommonHooks`/`TriState`/`IShearable`, rich-soil logic, signs as block classes | Phase 0. Uses B's block-entity types by name only. | 0 javac errors in owned files; `ModBlocks` registers; soil tags renamed (`mushroom_grow_block` to `overrides_mushroom_light_requirement`, `bamboo_plantable_on` to `supports_bamboo`, rich soil added to `supports_*`). |
| **B: Block entities, inventory, menu, transfer, network** | `common/block/entity/**` (including `container/`, `inventory/`, `dispenser/`), `compat/**`, `common/registry/{ModBlockEntityTypes,ModMenuTypes}.java`, `common/network/**` (new), `common/advancement/**` (new), `common/registry/ModAdvancements.java` (new) | ValueInput/ValueOutput, `preRemoveSideEffects`, Fabric Transfer (section 3), `ExtendedMenuType`, `CookingPotMenu` as a non-generic `RecipeBookMenu`, data-driven `DispenseBehavior` for the cutting board (section 0.7), payloads (section 6), `CuttingBoardTrigger` | Phase 0; the recipe API signatures from D (stub them if late) | 0 errors in owned files; a hopper inserts into the pot top and extracts the meal from the side (manual or gametest); payloads registered. |
| **C: Items, food, effects, entities** | `common/item/**`, `common/FoodValues.java`, `common/effect/**`, `common/entity/**`, `common/registry/{ModItems,ModMaterials,ModDataComponents,ModEffects,ModEntityTypes,ModCreativeTabs,ModSounds,ModParticleTypes,ModDamageTypes,RegistryAliases}.java`, `common/tag/**`, `common/utility/{ItemUtils,TextUtils,MathUtils,ListUtils,RegistryUtils}.java`, `data/*/tags/item/**`, the new `LivingEntityDamageMixin` | Consumables and food (row 17), `ToolMaterial` and knives (row 20), `SignItem`, `ItemNameBlockItem`, ability-to-tag (section 2), backstab and knockback mixins, `DefaultItemComponentEvents` (soups, stack size), compost and fuel components (section 0.8), `FabricParticleTypes`, `appendHoverText`, skillet logic | Phase 0; A's `ModBlocks` names | 0 errors in owned files; every item registers with an id; knives are tagged `c:tools/knife`. |
| **D: Recipes, loot, events, config** | `common/crafting/**`, `common/loot/**` (new), `common/event/**` (new), `common/Configuration.java`, `common/ConfigLoader.java` (new), `common/registry/{ModRecipeTypes,ModRecipeSerializers,ModIngredientTypes,ModConditionCodecs,ModLootFunctions,ModLootModifiers,ModChestLootTables}.java`, `common/utility/RecipeUtils.java`, `common/EnumParameters.java` (delete) | Section 5 (server side), section 1 loot modifiers and chest injection, loot functions (`CopySkillet`, `SmokerCook`), resource condition `vanilla_crates_enabled`, villager-trade data, all event hooks from section 4 not owned by others (`UseBlockCallback` for cake and cutting board, `UseEntityCallback`), the config loader (section 8) | Phase 0 | 0 errors in owned files; `/reload` with no recipe or loot parse errors (after E's data lands); `/loot` shows straw from wheat and the cake-slice drop. |
| **E: World gen, data and datagen** | `common/world/**`, `common/registry/{ModBiomeFeatures,ModBiomeModifiers,ModPlacementModifiers}.java`, `src/main/resources/data/**` (except the tags owned by A and C), new `src/datagen/**`, `build.gradle` (datagen config), the `StructureTemplatePoolAccessor` mixin | Section 9 (biome modifiers, features, village pools), section 7 datagen for recipes, loot tables, advancements, worldgen and `context_int_provider`; delete `data/neoforge/**`; convert the loot-modifier JSON to the 26.4 condition format; move the biome-modifier files | Phase 0; read-only on C and D registries (datagen runs after A to D compile) | Server starts with 0 datapack errors in the log; wild crops generate (`/place feature`); compost heaps appear in a village; `runDatagen` is reproducible. |
| **F: Client** | `src/client/**`, `src/main/resources/assets/**`, `farmersdelight.client.mixins.json`, `integration/jei/**` (new, in a client or compat source set) | Section 10 (renderers, `CookingPotScreen`, HUD, tooltips, particles, skillet item model and arm pose, canvas-sign models, textures and blockstates, sign edit screens), item model definitions (or the `FabricModelProvider` part of E's datagen, coordinate on `assets/`), the optional recipe-book client (section 5), JEI plugin (section 11) | Phase 0; B (menu and BE classes), C (items) | `runClient`: world loads, all items and blocks render with no missing models in the log, the cooking pot GUI works, signs render. |

**Order and integration.**
1. Phase 0.
2. A, B, C and D run in parallel. Each measures done-ness as "errors in the file set I own" (`./gradlew compileJava 2>&1 | grep -E '<my paths>' | sort -u | wc -l` reaches 0); cascading errors from other streams are ignored.
3. E and F start in parallel with them. E's datagen and F's model provider only run after A to D compile.
4. Phase Z (serial, one agent): full `compileJava` reaches 0, then `runServer` smoke test, `runClient` smoke test, then a gametest for the hopper/pot, loot modifiers and cutting-board recipes. Update `PORTING.md`. Delete `port/neoforge-src` files once their port is merged.

**Ownership rules to avoid merge conflicts.**
- `FarmersDelight.java` and the mixin JSON are touched only in Phase 0 and Phase Z.
- `ModTags`/`CommonTags` belong to C; A requests block tags from C by name via a short message, or adds them in a new `ModBlockTags` that A owns.
- `fabric.mod.json` belongs to F; F adds the JEI entrypoint and the `suggests` entry.

## Items not verified, in one place

- **Recipes and loot modifiers**
  - `ReloadableServerRegistries.Holder#lookup()` exposing a Fabric reloadable registry (section 1).
  - That `StackedItemContents.canCraft` honours Fabric `CustomIngredient` (section 5).
  - `"fabric:any"`/`"fabric:difference"`: the exact type ids were inferred from class strings (`fabric` plus `difference`/`any`). Check them against a Fabric datagen run.
- **Biome modifiers:** `BiomeSelectionContext` and `BiomeModificationContext` member names; the type id `fabric:add_features` (section 9).
- **Game rules:** the 26.4 name of the mob-griefing `GameRule` constant.
- **Rendering**
  - The particle-provider class shape.
  - The `AvatarRenderer` extract method name.
  - How render layers (cutout) are declared in 26.4.
- **Smaller API details**
  - `Consumable#onConsumeEffects` accessor name.
  - `CompoundTag#getCompoundOrEmpty`.
  - `ComponentSerialization` class name.
  - `Prediction` constants.
  - `Block.pushEntitiesUp` location.
  - `updateEntityAfterFallOn` replacement.
- **Build and integrations**
  - The JEI 26.4 Fabric artifact coordinates and plugin entrypoint key (Maven hosts are blocked here).
  - REI and EMI 26.4: no builds found.
  - The Loom 1.19 data-generation DSL.
- **Behaviour**
  - Whether Fabric networking handlers run on the main thread.
  - Whether the hoe's vanilla "air above" check is applied for `BlockTransformerHelper` tilling.
  - Setting `DISPENSE_BEHAVIOR` on vanilla tools through `DefaultItemComponentEvents` (it needs registry context).
