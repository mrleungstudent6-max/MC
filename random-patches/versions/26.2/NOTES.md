# RandomPatches 26.2（Fabric、NeoForge、Forge）

## 已完成

- 連線逾時：讀取、登入、keep-alive 間隔及逾時；keep-alive 逾時不會短過間隔
- 封包大小上限：壓縮封包、NBT、客戶端自訂 payload
- 玩家、鞘翅、載具速度上限
- 船：水下彈出乘客延遲、流動水下浮力、跌落傷害
- 實體：MC-2025 碰撞箱、在有水的鍋釜內算濕身、動物求愛愛心、生物可以走過路軌、重複 UUID
- 玩家頭顱堆疊（兩種模式）、附魔書無光效
- 按鍵：第二疾跑鍵、下坐騎鍵、旁白鍵、暫停鍵
- 自訂視窗標題及圖示、FPS 滑桿步距、略過實驗性設定警告、離線後返回主選單、竹的亮度計算、貢獻者披風
- 重新載入設定指令、停用 DataFixerUpper（預設關閉）

## 沒有移植，以及原因

| 設定 | 原因 |
| --- | --- |
| `fixVillagerRobeTextures` | 原版村民長袍高度已經是 20 |
| `fixInvisiblePlayerModel` | 原版 `AvatarRenderer` 已限制 `acos` 的輸入 |
| `fixEndPortalsOnlyRenderingFromAbove` | 原版已繪畫上下兩面 |
| `fixWaterInCauldronsRenderingAsOpaque` | 渲染層改由貼圖透明度決定（只讀過程式碼，沒有在遊戲內比對） |
| `fixRecipeBookNotMovingIngredientsWithTags` | 原版配對材料時已不比較其他 components |
| `removeGlowingEffectFromPotions` | 原版藥水已沒有光效 |
| `toggleGUI`、`toggleDebugInfo` | 原版已有可更改的按鍵 |
| `doubleTapSprintingWhileFlying` | 原版飛行時已可雙擊疾跑 |

## 與原 mod 不同

- 旁白鍵預設沒有綁定，此時沿用原版 Ctrl + B。
- 暫停鍵改鍵後，Esc 仍可關閉畫面，但不會再開啟暫停選單。
- MC-2025 只會還原極小的誤差（小於 0.0001），避免覆蓋 `/data` 改過的位置。
- 停用 DataFixerUpper 時，會拒絕載入其他版本的世界。26.2 另有檔案層面的 FileFixerUpper，這部分沒有停用。
- 按鍵設定及 FPS 滑桿步距需要重新啟動遊戲才生效。

## 測試

- Fabric、NeoForge、Forge：編譯成功。
- Forge：正式 jar 建置成功，已放入 `dist/`；客戶端啟動測試在 240 秒內仍在下載遊戲資源，未啟動遊戲，沒有結果。
- Fabric、NeoForge：正式 jar 未及建置，亦未啟動過遊戲。
- Forge 專用伺服器：成功啟動，伺服器端 mixin 檢查通過（SELFTEST mixin audit PASSED）。
- **客戶端 mixin 未在任何 loader 驗證過能否套用**；Fabric、NeoForge 的伺服器端亦未驗證；沒有逐項試玩功能。
