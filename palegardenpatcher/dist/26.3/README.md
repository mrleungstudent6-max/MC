# 26.3 測試結果

2026-12-25，Linux、OpenJDK 25，真實 dedicated server，測試的就是這裡的 jar。

| Loader | 版本 | SHA-256 | 結果 |
|---|---|---|---|
| fabric | 0.20.1 | `a33415fce44927b85ccb28d6635ee60bf129a715795cbfa797ba68509c7ab911` | 通過 |
| forge | 66.1.13 | `025ff4bf48cf3a8f31105bb015abc8a213bd71bd80d4a1bfa2b5869169e2a376` | 通過 |
| neoforge | 26.3.0.119 | `3efee838c638af1fc17a2b2aedf3169556f0c77cbb00fa44b080d85dad2b6573` | 通過 |

每個 loader 啟動三次（新版 probe、舊版 probe、只裝本 mod），每次都去到 `Done` 並正常關閉，log 沒有本 mod 的 error 或 warning。
Probe 用 reflection 呼叫 `Identifier.parse`、`tryParse`、`fromNamespaceAndPath`，三者結果一致：

| 輸入 | BWG 2.5.0 + Wetland Whimsy 2.0.0 | BWG 2.4.8 + Wetland Whimsy 1.2.4 |
|---|---|---|
| `biomeswevegone:skyrise_vale` | `biomeswevegone:skyris_vale` | 不變 |
| `wetland_whimsy:swamp_spider` | `wetland_whimsy:infected_spider` | 不變 |
| `wetland_whimsy:limestone` | `wetland_whimsy:lemonstone` | 不變 |
| `minecraft:stone` | 不變 | 不變 |

未測試：真正的 BWG／Wetland Whimsy（probe 只借用 mod id 和版本號）、含舊 id 的存檔、其餘 remap 規則、client。
