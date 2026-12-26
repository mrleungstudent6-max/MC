# 1.20.1 測試結果

2026-12-25 在真實 dedicated server（Java 17）測試，兩個 loader 都通過。

| Jar | Loader | 結果 |
|---|---|---|
| `bmcpalegardenpatcher-fabric-1.20.1-0.3.0_projectid-1902564.jar` | Fabric Loader 0.20.1（無 Fabric API） | 去到 Done，通過 |
| `bmcpalegardenpatcher-neoforge-1.20.1-0.3.0_projectid-1902564.jar` | NeoForge 47.1.106 | 去到 Done，通過 |

用一個假的 `biomeswevegone` 2.5.0 probe mod，經 reflection 呼叫 `ResourceLocation(String)`（parse）
和 `tryParse`，兩條路徑結果相同：

| 輸入 | 輸出 |
|---|---|
| `biomeswevegone:skyrise_vale` | `biomeswevegone:skyris_vale` |
| `dtkupd:pale_oak_log` | `palegarden:pale_log` |
| `palegarden:pale_log` | `vanillabackport:pale_oak_log` |
| `minecraft:stone`、`stone` | `minecraft:stone`（不變） |

- 指令測試：`setblock 0 200 0 dtkupd:green_birch_leaves` 真的放了 `minecraft:birch_leaves`。
- 對照：同一 server 不放 patcher 時，以上 id 全部沒有轉換，指令回報 Unknown block type。
- Log 沒有來自本 mod 的 error 或 warning。其餘訊息（離線模式、Yggdrasil key、NeoForge 自身 library）
  與本 mod 無關，對照組也有。
- NeoForge 首次測試有 `Missing metadata in pack mod:bmcpalegardenpatcher` warning，加入 `pack.mcmeta` 後消失。
  最終 jar 是沿用首次測試生成的世界重測；全新世界生成是用未加 `pack.mcmeta` 的 jar 測試，class 沒有改變。

## 未測試

- 遊戲 client 和單人世界
- 真正的 Biomes We've Gone、Pale Garden、VanillaBackport、DTKUPD，以及用這些 mod 的舊存檔
- 表內其餘的 remap 項目
- 其他 loader 版本
