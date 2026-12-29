# RandomPatches 1.20.4（Fabric、Forge、NeoForge）

以 1.20.1 版為底，功能相同。因 Minecraft 改動而調整：keep-alive、自訂 payload、披風、除錯畫面按鍵、開啟世界的警告、停用 DataFixerUpper 時的版本檢查。

## 沒有移植

| 選項 | 原因 |
|---|---|
| fixEndPortalsOnlyRenderingFromAbove | 遊戲已會繪製上下兩面 |
| fixVillagerRobeTextures | 遊戲已修正 |
| removeGlowingEffectFromPotions | 藥水已沒有附魔光效 |

## Forge

Forge 1.20.4 的正式遊戲仍使用 SRG 名稱，所以用 `forge-1.20.4/` 內的 ForgeGradle 6（自帶 Gradle 8）編譯。

## 測試

| Loader | 編譯 | 用戶端 | 伺服器 |
|---|---|---|---|
| Fabric | ✅ | ✅ | ✅ |
| Forge | ✅ | ✅ | ✅ |
| NeoForge | ✅ | ✅ | ✅ |

用戶端：到達主選單、所有 mixin 套用成功、開關過設定畫面。伺服器：完成啟動、mixin 套用成功。在開發環境進行。

Forge 另外在正式安裝的遊戲（49.2.13）測試過：用戶端用同一份程式碼的自我測試版，伺服器用 `dist/` 的 jar。

未測試：進入世界後各項功能的實際效果、按鍵，以及把 Fabric、NeoForge 的 jar 放入正式遊戲。
