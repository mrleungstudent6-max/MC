# 1.18.2 測試紀錄

在真實 dedicated server（Java 17）用這裡的 jar 測試，日期 2026-12-25 (UTC)。

| Jar | Loader | 結果 | SHA-256 |
|---|---|---|---|
| `bmcpalegardenpatcher-fabric-1.18.2-0.3.0_projectid-1902564.jar` | Fabric Loader 0.20.1 | 通過 | `783564eaeac38e4f5caa33ace2aef3293a0d0290b124ef7786bcad4699cacaff` |
| `bmcpalegardenpatcher-forge-1.18.2-0.3.0_projectid-1902564.jar` | Forge 40.3.12 | 通過 | `74e0cfbb8dde49c48dbe5876cba8a7b56f4a77439329c24dea976d8ecf83ef0c` |

## 測試方法

一個 probe mod（不在 repo 內）在伺服器啟動時用 reflection 解析 id。每個 loader 跑兩個組合，全部去到 `Done` 並正常 `stop`（exit 0）。

| 輸入 | probe 為 `biomeswevegone` 2.5.0 | probe 為 `palegarden` 2.5.0（對照組） |
|---|---|---|
| `biomeswevegone:skyrise_vale` | `biomeswevegone:skyris_vale` | 不變 |
| `dtkupd:pale_oak_log` | `palegarden:pale_log` | `palegarden:pale_log` |
| `palegarden:pale_log` | `vanillabackport:pale_oak_log` | 不變 |
| `minecraft:stone`、`stone` | `minecraft:stone` | `minecraft:stone` |

- 1.18.2 原版沒有 `parse` 方法，parse 路徑是 constructor `ResourceLocation(String)`。
- tryParse 路徑：Fabric `class_2960.method_12829`，Forge `m_135820_`。
- Forge 40.3.12 自己加的 `ResourceLocation.parse(String)` 也通過。
- Console 指令 `setblock 0 10 0 dtkupd:green_birch_leaves` 真的放出 `minecraft:birch_leaves`（用 `execute if block` 確認）。

世界類型：兩個 loader 的 `biomeswevegone` 組合都在預設世界跑過，`palegarden` 對照組用 flat world。

## Log

沒有來自本 mod 的 error 或 warning。以下訊息與本 mod 無關：

- Forge 首次啟動建立 `fml.toml` 時，有時出現 `ParsingException ... [maxThreads]`；發生在載入 mod 之前，由 FML 的 config watcher 引起。
- `No key layers in MapLike[{}]`：測試用 `level-type=flat` 而沒有 generator settings。之前用預設世界跑時沒有出現。

首次測試時 Forge jar 欠 `pack.mcmeta`，令 log 有兩條關於本 mod 的 warning；已加入（resource 8、data 9），並用最終 jar 重新測試兩個組合。

## 沒有測試

- 客戶端（遊戲畫面、單人世界）。
- 真正的 Biomes We've Gone、Pale Garden、DTKUPD、VanillaBackport 模組。
- 載入含舊 id 的舊存檔。
- 其他 loader 版本；其餘 remap 規則沒有逐條測試。
- 用兩個參數建立的 id（`new ResourceLocation(namespace, path)`）不經這個 hook，不會 remap，本次沒有測試。
