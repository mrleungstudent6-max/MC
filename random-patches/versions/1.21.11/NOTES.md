# RandomPatches 1.21.11 筆記

## 已完成（Fabric、NeoForge、Forge 共用同一份程式碼）

- 連線：讀取逾時、登入逾時、keep-alive 間隔與逾時
- 封包大小：壓縮封包、NBT、客戶端自訂 payload
- 速度限制：一般、鞘翅、載具
- 錯誤修正：MC-2025（儲存時碰撞箱誤差）、動物繁殖愛心、水鍋內的實體視為潮濕、生物不肯跨過鐵軌、玩家頭顱無法堆疊、重複的實體 UUID、水鍋的水不透明
- 船：流動水下的浮力、水下逐出乘客的時間（-1 = 永不）
- 按鍵：次要疾跑、下坐騎、旁白、暫停
- 視窗：自訂標題與圖示
- 客戶端：竹子渲染最佳化、附魔書去光效（預設關）、停用實驗性設定警告、幀率滑桿間距、離線後回主選單（預設關）、貢獻者披風
- 其他：`/rpconfigreload`（擁有者權限）、停用 DataFixerUpper（開啟後拒絕載入其他版本的世界）、mixin 黑名單

## 沒有移植與原因

| 選項 | 原因 |
|---|---|
| `fixEndPortalsOnlyRenderingFromAbove` | 原版現在上下兩面都會渲染 |
| `fixVillagerRobeTextures` | 原版模型的長袍高度已是 20 |
| `fixInvisiblePlayerModel` | 原版已限制數值，不再出現 NaN |
| `toggleGUI`、`toggleDebugInfo` | 原版已可自訂這兩個按鍵 |
| `doubleTapSprintingWhileFlying` | 原版在空中雙擊前進鍵已可疾跑 |
| `removeGlowingEffectFromPotions` | 原版藥水已沒有光效 |
| `fixBoatFallDamage` | 原版的船不再因墜落損壞 |
| `fixRecipeBookNotMovingIngredientsWithTags` | 原版配方書已接受帶有元件的物品（損壞、附魔、改名的除外） |

這些選項仍留在設定檔中，但設定畫面不會顯示。

## 差異

- 旁白鍵預設未綁定，此時 Ctrl+B 照舊；綁定後改用新按鍵。
- MC-2025 只會還原誤差小於 0.001 的碰撞箱，避免實體被移動後套用舊的碰撞箱。
- 貢獻者名單從 GitHub 下載；下載失敗時只記錄警告。

## 測試

| Loader | 編譯 | 用戶端 | 伺服器 |
|---|---|---|---|
| Fabric | ✅ | ✅ | ✅ |
| Forge | 未測試 | 未測試 | 未測試 |
| NeoForge | ✅ | ✅ | ✅ |

用戶端：到達主選單、所有 mixin 套用成功、開關過設定畫面。伺服器：完成啟動、mixin 套用成功。全部在開發環境進行。

未測試：進入世界後各項功能的實際效果、按鍵、把 `dist/` 的 jar 放入正式遊戲。
