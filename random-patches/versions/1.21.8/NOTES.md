# RandomPatches 1.21.8（Fabric、Forge、NeoForge）

以 1.21.1 版為底，並加上 MC-2025（儲存邊界框）。下坐騎鍵改在按鍵輸入處處理，船的修正改在 `AbstractBoat`。

## 沒有移植

| 選項 | 原因 |
|---|---|
| fixVillagerRobeTextures | 原版模型的長袍已是 20 像素高 |
| removeGlowingEffectFromPotions | 原版藥水已沒有附魔光效 |
| fixInvisiblePlayerModel | 原版已限制數值 |
| fixBoatFallDamage | 原版的船不再因墜落損壞 |
| fixRecipeBookNotMovingIngredientsWithTags | 原版配方書已接受帶有元件的物品（損壞、附魔、改名的除外） |
| doubleTapSprintingWhileFlying | 原版飛行時已可雙擊疾跑 |

Forge 自己另存一份方塊渲染層，水鍋釜的修正兩處都有處理。

## 測試

| Loader | 編譯 | 用戶端 | 伺服器 |
|---|---|---|---|
| Fabric | ✅ | ✅ | ✅ |
| Forge | ✅ | ✅ | ✅ |
| NeoForge | ✅ | ✅ | ✅ |

用戶端：到達主選單、所有 mixin 套用成功、開關過設定畫面。伺服器：完成啟動、mixin 套用成功。在開發環境進行。

未測試：進入世界後各項功能的實際效果、按鍵、把 `dist/` 的 jar 放入正式遊戲。
