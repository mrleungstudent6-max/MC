# 1.21.11 測試結果

在真實 dedicated server（Java 21、Linux、flat world、offline mode）啟動，全部去到 `Done`，並以 `stop` 正常關閉（exit 0）。

| Loader | 測試版本 | 新版 probe（BWG 2.5.0 / WW 2.0.0） | 舊版 probe（2.4.8 / 1.2.4） |
|---|---|---|---|
| Fabric | Loader 0.20.1（無 Fabric API） | 通過 | 通過，不 remap |
| Forge | 61.2.6 | 通過 | 通過，不 remap |
| NeoForge | 21.11.48 | 通過 | 通過，不 remap |

Probe 是只有 modid 和版本號的假 mod（不在 repo 內），啟動時用 reflection 呼叫 `parse`、`tryParse`、`fromNamespaceAndPath`。
每個 loader 三個方法的結果都一樣：

| 輸入 | 新版 | 舊版 |
|---|---|---|
| `biomeswevegone:skyrise_vale` | `biomeswevegone:skyris_vale` | 不變 |
| `wetland_whimsy:swamp_spider` | `wetland_whimsy:infected_spider` | 不變 |
| `minecraft:stone` | 不變 | 不變 |

Log 沒有來自本 mod 的 warning 或 error。其餘 warning/error 來自測試環境（連不到 Mojang 伺服器、offline mode）、
首次產生設定檔、Minecraft／loader 本身，以及 Forge 上沒有 `pack.mcmeta` 的 probe mod。

Forge 首次測試時有 `Missing metadata in pack mod:bmcpalegardenpatcher`，已加入 `pack.mcmeta` 修正並重測。

## 沒有測試

- Client（只測過 dedicated server）
- 真正的 Biomes We've Gone / Wetland Whimsy，以及載入含舊 id 的舊存檔
- 其餘 Wetland Whimsy remap 條目（只試了 `swamp_spider`）
- 其他 loader 版本，或與其他 mod 一起使用

## SHA-256

```
94df7f86f3dac483934e9ba536a6a66ddcefce27a4f3fa23cff91806f228caf2  bmcpalegardenpatcher-fabric-1.21.11-0.3.0_projectid-1902564.jar
8ce5e2a3d7ddb5e0c70f88437d0cea8c01186bb253ae7b9677f0273403aff1cc  bmcpalegardenpatcher-forge-1.21.11-0.3.0_projectid-1902564.jar
8c75f188313f065c7b89029a055d42fc706c655770be520960b9e3e26619ef3b  bmcpalegardenpatcher-neoforge-1.21.11-0.3.0_projectid-1902564.jar
```
