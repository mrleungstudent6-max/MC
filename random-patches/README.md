# RandomPatches 移植版（2.4.4）

[RandomPatches](https://github.com/TheRandomLabs/RandomPatches)（作者 TheRandomLabs，MIT 授權）嘅非官方移植：修正一批 Minecraft bug，同埋加一啲可以調校嘅選項。

## 支援版本

| Minecraft | Fabric | Forge | NeoForge | Java |
|---|---|---|---|---|
| 1.18.2 | ✅ | ✅ | – | 17 |
| 1.19.2 | ✅ | ✅ | – | 17 |
| 1.20.1 | ✅ | ✅ | –（見下） | 17 |
| 1.20.4 | ✅ | ✅ | ✅ | 17 |
| 1.21.1 | ✅ | ✅ | ✅ | 21 |
| 1.21.4 | ✅ | ✅ | ✅ | 21 |
| 1.21.8 | ✅ | ✅ | ✅ | 21 |
| 1.21.11 | ✅ | ✅ | ✅ | 21 |
| 26.1.2、26.2、26.3、26.4.1 | ✅ | ✅ | ✅ | 25 |

- jar 喺 [`dist/`](dist)，檔名係 `RandomPatches-<Loader>-<Minecraft 版本>-2.4.4.jar`。
- NeoForge 冇 1.18.2 同 1.19.2；1.20.1 只有 Forge 版。
- Quilt 冇獨立版本，亦冇測試過；理論上可以試 Fabric jar。

## 安裝

將啱版本同 loader 嘅**一個** jar 放入 `mods/`。Fabric 可以另外裝 Mod Menu，由嗰度開設定畫面；Forge／NeoForge 喺 Mods 清單開。

## 功能

- **連線**：讀取、登入、keep-alive 逾時；封包大小上限；玩家／鞘翅／載具速度上限。
- **修正 bug**：MC-2025、重複實體 UUID、玩家頭顱唔可以堆疊、動物繁殖愛心、生物唔過路軌、水鍋釜入面唔算濕身、船跌落傷害等。
- **船**：流水下嘅浮力、水底幾耐先彈乘客出嚟。
- **按鍵**：第二疾跑鍵、落坐騎、旁白、暫停等。
- **畫面**：自訂視窗標題同圖示、附魔書去光效、跳過實驗性設定警告、FPS 滑桿間距、離線後返主選單、貢獻者披風。
- **其他**：`/rpconfigreload` 重新載入設定（要最高權限）、停用 DataFixerUpper（預設關）、`mixinBlacklist`。

有啲功能喺新版 Minecraft 已經係原版內容或者原版已修正，就冇再移植，設定畫面亦會隱藏。每個版本有咩、冇咩、點解，睇 `versions/<Minecraft 版本>/NOTES.md`。

## 設定

`config/randompatches.json`，選項同預設值跟原 mod（原 mod 用 TOML，舊設定檔唔會自動轉換）。

> ⚠️ `disableDataFixerUpper` 開咗之後，其他版本嘅世界唔會升級，會拒絕載入。開之前請先備份。

## 測試

每個版本 × loader 都用開發環境行過以下自動測試，結果如下：

| Minecraft | Loader | 編譯 | 用戶端 | 伺服器 |
|---|---|---|---|---|
| 1.18.2 | Fabric | ✅ | ✅ | ✅ |
| 1.18.2 | Forge | ✅ | ✅ | ✅ |
| 1.19.2 | Fabric | ✅ | ✅ | ✅ |
| 1.19.2 | Forge | ✅ | ✅ | ✅ |
| 1.20.1 | Fabric | ✅ | ✅ | ✅ |
| 1.20.1 | Forge | ✅ | ✅ | ✅ |
| 1.20.4 | Fabric | ✅ | ✅ | ✅ |
| 1.20.4 | Forge | ✅ | ✅ | ✅ |
| 1.20.4 | NeoForge | ✅ | ✅ | ✅ |
| 1.21.1 | Fabric | ✅ | ✅ | ✅ |
| 1.21.1 | Forge | ✅ | ✅ | ✅ |
| 1.21.1 | NeoForge | ✅ | ✅ | ✅ |
| 1.21.4 | Fabric | ✅ | ✅ | ✅ |
| 1.21.4 | Forge | ✅ | ✅ | ✅ |
| 1.21.4 | NeoForge | ✅ | ✅ | ✅ |
| 1.21.8 | Fabric | ✅ | ✅ | ✅ |
| 1.21.8 | Forge | ✅ | ✅ | ✅ |
| 1.21.8 | NeoForge | ✅ | ✅ | ✅ |
| 1.21.11 | Fabric | ✅ | ✅ | ✅ |
| 1.21.11 | Forge | ✅ | ✅ | ✅ |
| 1.21.11 | NeoForge | ✅ | ✅ | ✅ |
| 26.1.2 | Fabric | ✅ | ✅ | ✅ |
| 26.1.2 | Forge | ✅ | ✅ | ✅ |
| 26.1.2 | NeoForge | ✅ | ✅ | ✅ |
| 26.2 | Fabric | ✅ | ✅ | ✅ |
| 26.2 | Forge | ✅ | ✅ | ✅ |
| 26.2 | NeoForge | ✅ | ✅ | ✅ |
| 26.3 | Fabric | ✅ | ✅ | ✅ |
| 26.3 | Forge | ✅ | ✅ | ✅ |
| 26.3 | NeoForge | ✅ | ✅ | ✅ |
| 26.4.1 | Fabric | ✅ | ✅ | ✅ |
| 26.4.1 | Forge | ✅ | ✅ | ✅ |
| 26.4.1 | NeoForge | ✅ | ✅ | ✅ |

- **用戶端**：到達主選單，所有 mixin 都套用到，並且開關過一次設定畫面。
- **伺服器**：完成啟動，所有伺服器端 mixin 都套用到。
- **未測試**：入世界逐項試功能嘅實際效果、按鍵、連線、同其他 mod 嘅相容性，同埋將 `dist/` 嘅 jar 放入正式遊戲（Forge 1.20.4 除外，呢個喺正式安裝嘅遊戲試過啟動）。用喺重要嘅世界之前請先備份。

## 自己編譯

睇 [`PORTING.md`](PORTING.md)；一次過編譯全部用 `./build-all.sh`。

## 授權

MIT，見 [`LICENSE.txt`](LICENSE.txt)。
