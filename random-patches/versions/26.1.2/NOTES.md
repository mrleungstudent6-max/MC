# 26.1.2

## 已移植

- 連線：讀取逾時、登入逾時、KeepAlive 間隔與逾時
- 封包大小：壓縮封包、NBT、客戶端 custom payload（只適用於未註冊的 payload）
- 玩家、鞘翅、載具速度上限
- 船：流水下的浮力、水底踢出乘客的延遲（-1 = 永不）
- 修正：動物繁殖愛心、生物不過鐵軌、大鍋內不算濕、MC-2025、重複 UUID、玩家頭顱堆疊
- 視窗標題與圖示（在設定畫面更改後即時更新）
- FPS 滑桿步距、斷線後回主選單、關閉實驗性設定警告、附魔書不發光、竹子渲染最佳化、貢獻者披風
- 按鍵：次要疾跑、下坐騎、旁白、暫停
- 重新載入設定的指令（預設 `rpconfigreload`，需最高權限）

## 與原版模組的分別

- MC-2025：只在儲存的碰撞箱與重新計算的相差不足 0.001 時才還原，避免蓋過其他原因造成的位置或大小改變。
- 暫停鍵改了之後，Esc 仍可關閉畫面，但不會再開啟暫停選單。
- 旁白鍵未綁定時，原版的 Ctrl + B 照常可用。
- 按鍵的開關要重啟遊戲才生效；FPS 滑桿步距亦然。

## 沒有移植

| 選項 | 原因 |
| --- | --- |
| `fixRecipeBookNotMovingIngredientsWithTags` | 原版已只按物品配對 |
| `fixVillagerRobeTextures` | 原版模型的長袍高度已正確 |
| `fixInvisiblePlayerModel` | 原版已修正 |
| `removeGlowingEffectFromPotions` | 藥水在原版已不發光 |
| `doubleTapSprintingWhileFlying` | 原版已可在飛行時雙擊疾跑 |
| `toggleGUI`、`toggleDebugInfo` | 原版已有可自訂的按鍵 |
| `fixEndPortalsOnlyRenderingFromAbove` | 原版已渲染上下兩面 |
| `fixBoatFallDamage` | 原本要修正的程式碼已不存在 |
| `fixWaterInCauldronsRenderingAsOpaque` | 原本用的渲染層表已不存在；未在遊戲內核對水的外觀 |
| `disableDataFixerUpper` | 舊存檔升級改用新的 FileFixerUpper，停用有損壞存檔的風險 |

## 測試

| Loader | 編譯 | 用戶端 | 伺服器 |
|---|---|---|---|
| Fabric | 未測試 | 未測試 | 未測試 |
| Forge | 未測試 | 未測試 | 未測試 |
| NeoForge | 未測試 | 未測試 | 未測試 |

用戶端：到達主選單、所有 mixin 套用成功、開關過設定畫面。伺服器：完成啟動、mixin 套用成功。全部在開發環境進行。

未測試：進入世界後各項功能的實際效果、按鍵、把 `dist/` 的 jar 放入正式遊戲。
