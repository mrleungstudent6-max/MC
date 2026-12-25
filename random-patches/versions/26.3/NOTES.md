# RandomPatches 2.4.4 — Minecraft 26.3

三個 loader(Fabric、NeoForge、Forge)共用同一份程式碼。

## 已完成

- **連線**:讀取、登入、keep-alive 逾時;壓縮封包、NBT、client 自訂封包上限;玩家、鞘翅、載具速度限制
- **修正**:MC-2025(儲存碰撞箱)、船的跌落傷害、流水下的船浮力與乘客彈出時間、站在有水的鍋釜內算是濕的、動物繁殖愛心、生物不肯過鐵軌、重複實體 UUID、玩家頭顱堆疊
- **Client**:視窗標題與圖示、離線後回主選單、關閉實驗性世界警告、附魔書不發光、幀率滑桿間隔、竹子亮度最佳化、貢獻者披風
- **按鍵**:第二疾跑鍵、下坐騎鍵、旁白鍵、暫停鍵
- **指令**:`rpreload`(名稱可在設定更改),需要最高權限

## 沒有移植(設定畫面已隱藏)

| 選項 | 原因 |
| --- | --- |
| fixVillagerRobeTextures | 原版長袍模型已經夠長 |
| fixInvisiblePlayerModel | 原版已限制 acos 的輸入值 |
| fixEndPortalsOnlyRenderingFromAbove | 原版已繪製上下兩面 |
| fixWaterInCauldronsRenderingAsOpaque | 繪製層改由材質決定,舊問題不存在 |
| removeGlowingEffectFromPotions | 原版藥水已不發光 |
| fixRecipeBookNotMovingIngredientsWithTags | 原版已改為按物品比對 |
| toggleGUI、toggleDebugInfo | 原版已有可更改的按鍵 |
| doubleTapSprintingWhileFlying | 原版已支援 |
| disableDataFixerUpper | 原版已延後處理;移除有損壞存檔的風險 |

## 與原版 mod 的分別

- 旁白鍵預設不綁定,未綁定時 Ctrl + B 照常運作。
- 改變視窗圖示或新增/移除按鍵的選項後要重新啟動遊戲。
- 自訂封包上限只影響原版不認識的封包;mod 自己註冊的封包由 loader 決定。

## 測試

- Fabric client:編譯成功、所有 mixin 套用成功(mixin audit PASSED)。
- 測試機沒有可用的 OpenGL/Vulkan,遊戲停在「No supported graphics backend」,**未到主選單**。
- **沒有測試**:NeoForge 與 Forge(未編譯完成,時間不足)、伺服器端、各項功能在遊戲內的實際效果。
- `dist/` 未有 26.3 的 jar;請在 `random-patches/` 執行 `./gradlew -p <fabric|neoforge|forge> -Pmc=26.3 clean build`。
