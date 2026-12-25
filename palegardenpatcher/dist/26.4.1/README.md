# 26.4.1 測試結果

2026-12-25，Linux、OpenJDK 25，真實 dedicated server，測試的就是這裡的 jar。

| Loader | 版本 | SHA-256 | 結果 |
|---|---|---|---|
| fabric | 0.20.1 | `667ee3061cfcc645dc42be816a334918215ebff03d851599a7c5041a3ddb7a01` | 通過 |
| forge | 68.0.2 | `f98c849f719d65ded0a57efde18941ee775eb983fccc9d6c9c13d1395d0ce53e` | 通過 |
| neoforge | 26.4.1.5-beta | `43b67a9dbe3932d0f27efdc4f40cb2db1a323e5d7b3b8af41f14454903cbeacd` | 通過 |

每個 loader 啟動三次（新版 probe、舊版 probe、只裝本 mod），每次都去到 `Done` 並正常關閉，log 沒有本 mod 的 error 或 warning。
Probe 用 reflection 呼叫 `Identifier.parse`、`tryParse`、`fromNamespaceAndPath`，三者結果一致：

| 輸入 | BWG 2.5.0 + Wetland Whimsy 2.0.0 | BWG 2.4.8 + Wetland Whimsy 1.2.4 |
|---|---|---|
| `biomeswevegone:skyrise_vale` | `biomeswevegone:skyris_vale` | 不變 |
| `wetland_whimsy:swamp_spider` | `wetland_whimsy:infected_spider` | 不變 |
| `wetland_whimsy:limestone` | `wetland_whimsy:lemonstone` | 不變 |
| `minecraft:stone` | 不變 | 不變 |

未測試：真正的 BWG／Wetland Whimsy（probe 只借用 mod id 和版本號）、含舊 id 的存檔、其餘 remap 規則、client。
