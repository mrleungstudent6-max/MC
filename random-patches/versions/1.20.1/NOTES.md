# RandomPatches 1.20.1（Fabric、Forge）

測試結果見下方「測試」。

## 已實作

逾時（讀取／登入／KeepAlive）、封包大小、玩家速度、船（浮力、離船延遲、摔落傷害）、停用 DataFixerUpper、MC-2025、水鍋釜潮濕、繁殖愛心、穿越鐵軌、玩家頭顱堆疊、重複 UUID、配方書、重新載入指令、水鍋釜半透明、玩家模型消失、附魔書光效、視窗標題與圖示、實驗性設定警告、幀率滑桿、竹子繪製、離線返回主選單、所有按鍵綁定、貢獻者披風。

## 與原版的分別

- 壓縮封包上限：1.20.1 檢查的是解壓後大小（原本上限 8 MiB）。
- 玩家頭顱：除擁有者外的 NBT（名稱、說明等）仍須相同才會堆疊。
- 重複 UUID：1.17 起遊戲會直接丟棄重複的實體，現改為由區塊載入時給予新 UUID。
- MC-2025：只在差距小於 0.001 時還原碰撞箱，避免影響手動改過位置的實體。
- 停用 DataFixerUpper 時，載入其他版本的世界會直接報錯，沒有專用畫面。
- 自訂視窗圖示只在有填寫路徑時才生效。

## 沒有實作

| 選項 | 原因 |
|---|---|
| fixEndPortalsOnlyRenderingFromAbove | 遊戲已會繪製上下兩面 |
| fixVillagerRobeTextures | 遊戲已修正（高度 20） |
| removeGlowingEffectFromPotions | 藥水已沒有附魔光效 |
| Amecs、Seamless Loading Screen 等模組整合 | 未移植 |

## 測試

（進行中）
