# 1.21.1 測試結果

2026-12-25，真實 dedicated server，Java 21。

| Jar | Loader | SHA-256 |
|---|---|---|
| `bmcpalegardenpatcher-fabric-1.21.1-0.3.0_projectid-1902564.jar` | Fabric Loader 0.20.1 | `9739d9f19cd91ef541ea36f295d7b13e91b7ccb76482830d213f79901129d4b0` |
| `bmcpalegardenpatcher-forge-1.21.1-0.3.0_projectid-1902564.jar` | Forge 52.1.22 | `40de8460f2ae755c586037362be08e046bb2711f4a9af0c348437facd421a36f` |

NeoForge 1.21.1 請用 upstream 版本。

## 做法

用兩個只有 modid 和版本號的 probe mod（`biomeswevegone`、`wetland_whimsy`）代替真 mod。伺服器載入 mod 時，probe 用
reflection 呼叫 `parse`、`tryParse`、`fromNamespaceAndPath` 並印出結果。

## 結果（Fabric 和 Forge 相同，三個 method 結果一致）

| 輸入 | BWG 2.5.0 / WW 2.0.0 | BWG 2.4.8 / WW 1.2.4 |
|---|---|---|
| `biomeswevegone:skyrise_vale` | `biomeswevegone:skyris_vale` | 不變 |
| `wetland_whimsy:swamp_spider` | `wetland_whimsy:infected_spider` | 不變 |
| `wetland_whimsy:limestone` | `wetland_whimsy:lemonstone` | 不變 |
| `wetland_whimsy:disc` | `wetland_whimsy:music_disc_nuke_the_swamps` | 不變 |
| `minecraft:stone`、`minecraft:limestone`、`stone` | 不變 | 不變 |

- 每次都去到 "Done"，並正常關閉（exit code 0）。
- 指令 `/summon wetland_whimsy:swamp_spider`：新版本時伺服器找的是 `infected_spider`，舊版本時是 `swamp_spider`。
- 對照組（有 probe、沒有這個 mod）：所有 id 不變。
- Log 沒有由這個 mod 引起的 error 或 warning。其餘的來自 probe mod（沒有 `pack.mcmeta`）、測試環境連不到 Mojang，
  以及 loader / Minecraft 本身（對照組也有）。

## 沒有測試

- 真正的 Biomes We've Gone、Wetland Whimsy 或 Better MC modpack，以及舊世界存檔升級
- 客戶端（只測過 dedicated server）
- 其他 loader 版本
- 其餘 remap 規則沒有逐條測試（上表 4 條有測）
- `ResourceLocation.tryBuild(namespace, path)`：沒有 hook，經它建立的 id 不會 remap（upstream 也沒有 hook）
