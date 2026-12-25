# RandomPatches 26.4.1（Fabric／NeoForge／Forge）

## 已移植

- **連線**：讀取逾時、登入逾時、keep-alive 間隔與逾時。
- **封包大小**：壓縮封包、NBT 標籤、伺服器收到的未知 custom payload。
- **速度上限**：一般、鞘翅、載具。
- **Bug 修正**：MC-2025（儲存精確 bounding box，只用來還原捨入誤差）、動物繁殖愛心、大鍋內的實體算作濕、生物可跨過鐵軌、玩家頭顱堆疊、重複實體 UUID。
- **船**：流動水下的浮力、乘客在水下被彈出的時間。
- **按鍵**：第二衝刺鍵、下坐騎、旁白（預設未綁定）、暫停。新增或移除按鍵的設定要重啟才生效。
- **視窗**：自訂標題、自訂圖示。
- **用戶端**：竹子亮度計算簡化、附魔書去除光效、略過實驗性設定警告、FPS 滑桿間距、斷線後回主選單、貢獻者披風。
- **終界傳送門**：原版已畫上下兩面；選項開啟時六面都會畫。
- **其他**：設定重載指令（需最高權限等級）、停用 DataFixerUpper（預設關閉；開啟時拒絕載入其他版本的世界）、mixin 黑名單。

## 沒有移植（設定畫面中已隱藏）

| 選項 | 原因 |
| --- | --- |
| `fixWaterInCauldronsRenderingAsOpaque` | 原版現在按貼圖透明度決定渲染層 |
| `fixVillagerRobeTextures` | 原版長袍模型高度已是 20 |
| `fixInvisiblePlayerModel` | 原版已把 `acos` 的輸入限制在 1 以內 |
| `toggleGUI`、`toggleDebugInfo` | 原版已有可改的按鍵 |
| `doubleTapSprintingWhileFlying` | 原版已不要求站在地面 |
| `removeGlowingEffectFromPotions` | 原版藥水已沒有光效 |
| `fixBoatFallDamage` | 原版的船已不會因墜落受損 |
| `fixRecipeBookNotMovingIngredientsWithTags` | 原版已接受帶有元件的材料（損壞、附魔、改名的除外） |

## 測試

| Loader | 編譯 | 用戶端 | 伺服器 |
|---|---|---|---|
| Fabric | 未測試 | 未測試 | 未測試 |
| Forge | ✅ | ✅ | ✅ |
| NeoForge | ✅ | 未測試 | 未測試 |

用戶端：到達主選單、所有 mixin 套用成功、開關過設定畫面。伺服器：完成啟動、mixin 套用成功。全部在開發環境進行。

未測試：進入世界後各項功能的實際效果、按鍵、把 `dist/` 的 jar 放入正式遊戲。
