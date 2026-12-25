# 26.2 測試結果

2026-12-25，Linux、OpenJDK 25，真實 dedicated server。三個 jar 都由 `./gradlew :26.2-<loader>:jar` build 出，測試的就是這裡的檔案。

| Loader | 版本 | SHA-256 | 結果 |
|---|---|---|---|
| Fabric | 0.20.1 | `5d13213e24a90a9ad0f74c7bb2cded96b8288ea81e10e842709ffbf049fb2ea2` | 通過 |
| Forge | 65.1.10 | `abcbb398e2fe8b70b136256e9d996813cec5b36a7241b69dd2e127ff6e853591` | 通過 |
| NeoForge | 26.2.0.95 | `af7fd109261f6c7dfd05f919aa0b73a8a169f9c43f5b60cf5c1be23390a1ca86` | 通過 |

每個 loader 啟動三次，每次都去到 `Done`，並以 `stop` 正常關閉（exit code 0）。
Probe mod 在載入時用 reflection 呼叫 `Identifier.parse`、`tryParse`、`fromNamespaceAndPath`，三個方法結果一致：

| 輸入 | BWG 2.5.0 + Wetland Whimsy 2.0.0 | BWG 2.4.8 + Wetland Whimsy 1.2.4 |
|---|---|---|
| `biomeswevegone:skyrise_vale` | `biomeswevegone:skyris_vale` | 不變 |
| `wetland_whimsy:swamp_spider` | `wetland_whimsy:infected_spider` | 不變 |
| `wetland_whimsy:blemish_rod` | `wetland_whimsy:filth_rod` | 不變 |
| `biomeswevegone:skyris_vale` | 不變 | 不變 |
| `minecraft:stone` | 不變 | 不變 |

`tryParse("BAD ID")` 仍然回傳 null。第三次啟動只裝本 mod，沒有 probe。

Log 沒有本 mod 的 error 或 warning。Forge 最初有 `Missing metadata in pack mod:bmcpalegardenpatcher`，加入 `versions/26.2/forge/pack.mcmeta` 後消失。
其餘 log 訊息來自 probe mod、測試環境不能連線到 Mojang，以及遊戲或 loader 本身。

## 未測試

- 真正的 Biomes We've Gone 和 Wetland Whimsy（probe 只是借用 mod id 和版本號）
- 載入含舊 id 的存檔
- 其餘 remap 規則逐條測試
- Client、連線遊玩、與其他 mod 一起使用
- 其他 loader 版本
