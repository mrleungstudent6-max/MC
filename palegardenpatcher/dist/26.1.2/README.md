# Minecraft 26.1.2 – 測試結果

2026-12-25，mod 0.3.0，OpenJDK 25，Linux，真實 dedicated server（超平坦世界，offline mode）。

| Loader | 版本 | 到達 "Done" | 新版 probe：remap | 舊版 probe：不 remap | 我們 mod 的 WARN/ERROR |
|---|---|---|---|---|---|
| Fabric | 0.20.1 | 是 | 通過 | 通過 | 無 |
| Forge | 64.1.8 | 是 | 通過 | 通過 | 無（修正後，見下） |
| NeoForge | 26.1.2.130 | 是 | 通過 | 通過 | 無 |

「新版」= 假 mod `biomeswevegone` 2.5.0 + `wetland_whimsy` 2.0.0；「舊版」= 2.4.8 + 1.2.4。
每個 id 都用 `Identifier.parse`、`tryParse`、`fromNamespaceAndPath` 各試一次，三者結果相同：

| 輸入 | 新版 | 舊版 |
|---|---|---|
| `biomeswevegone:skyrise_vale` | `biomeswevegone:skyris_vale` | 不變 |
| `biomeswevegone:skyris_vale` | 不變 | 不變 |
| `wetland_whimsy:swamp_spider` | `wetland_whimsy:infected_spider` | 不變 |
| `wetland_whimsy:limestone` | `wetland_whimsy:lemonstone` | 不變 |
| `minecraft:stone`、`minecraft:swamp_spider` | 不變 | 不變 |

## 測試中修正

Forge 原本對我們的 mod 印出 `Missing metadata in pack` 和 `Missing data pack`，因為 jar 沒有 `pack.mcmeta`。
已加入 `versions/26.1.2/forge/pack.mcmeta`，重新 build 後兩個 warning 消失。

## Log 內與本 mod 無關的訊息

- 測試環境連不到 Mojang（`yggdrasil public key`）、offline mode、超平坦設定（`No key layers`）、JVM 的 Unsafe/native access 警告。
- Forge 上 probe mod 自己沒有 `pack.mcmeta` 的 warning。
- Forge/NeoForge 的 `Appender DebugFile ... kqueue.Native`；NeoForge 移除本 mod 後照樣出現。

## 沒有測試

- 客戶端（單人遊戲、畫面、resource pack 載入）。
- 真正的 Biomes We've Gone、Wetland Whimsy 或 Better MC modpack。
- 載入含舊 id 的舊存檔。
- 規則表的其餘 id，以及其他 loader 版本。

## SHA-256

```
ebf69ba49768be1bf0f0ff16bd9886b24149bac3bb348245c364a783590671c4  bmcpalegardenpatcher-fabric-26.1.2-0.3.0_projectid-1902564.jar
0e7ed4adddcad630366cdc133b1c604e4e37a2d259ee7a3d9784d536c360ae1f  bmcpalegardenpatcher-forge-26.1.2-0.3.0_projectid-1902564.jar
d801f4182de005c09295aa73ee9d9ad7f5e30eae0d28073435be0cedff48bb5e  bmcpalegardenpatcher-neoforge-26.1.2-0.3.0_projectid-1902564.jar
```
