# Custom Main Menu – 多版本移植

[Custom Main Menu](https://github.com/lumien231/Custom-Main-Menu)（原作者 lumien231，MIT）嘅移植版：用 JSON 自訂 Minecraft 主選單，並且新增咗遊戲內 **Config Screen，每項功能都有 ON／OFF 開關**。只需裝喺 client。

## 支援版本

| Minecraft | Fabric | Forge | NeoForge |
|---|:-:|:-:|:-:|
| 1.16.5 | ✔ | ✔ | – |
| 1.18.2 | ✔ | ✔ | – |
| 1.19.2 | ✔ | ✔ | – |
| 1.20.1 | ✔ | ✔ | –（用 Forge jar，未測試） |
| 1.21.1 | ✔ | ✔ | ✔ |
| 1.21.2 | ✔ | – | ✔ |
| 1.21.3–1.21.8 | ✔ | ✔ | ✔ |
| 1.21.9 | ✔ | ✔ | ✔（見下） |
| 1.21.10 | ✔ | ✔ | ✔ |
| 1.21.11 | ✔ | ✔ | ✔ |
| 26.1.2 | ✔ | ✔ | ✔ |
| 26.2 | ✔ | ✔ | ✔ |
| 26.3 | ✔ | ✔ | ✔ |
| 26.4.1 | ✔ | ✔ | ✔ |

– = 該版本冇呢個 loader。Quilt 可試 Fabric jar，未測試。Jar 喺 [`dist/`](dist)，檔名係 `CustomMainMenu-<Loader>-<MC 版本>-<mod 版本>.jar`。

Fabric 需要 Fabric API；[Mod Menu](https://modrinth.com/mod/modmenu) 可選，冇裝嘅話主選單「模組」掣會變灰。

**NeoForge 1.21.9**：NeoForge 21.9.16-beta 自己有 bug，一開模組列表就會 crash（原版標題畫面都一樣），請唔好撳「模組」，或者改用 1.21.10。

## Config Screen

開啟方法：

- 主選單右上角嘅設定掣（熄咗 mod、返到原版標題畫面都仲會見到）
- 模組列表：Fabric 經 Mod Menu，Forge／NeoForge 用內置列表
- 選單 JSON 入面用 `"action": {"type": "openGui", "gui": "custommainmenu.config"}`

| 開關 | OFF 嘅效果 |
|---|---|
| 自訂主選單 | 整個 mod 停用，用返原版標題畫面 |
| 設定按鈕 | 隱藏右上角嘅掣 |
| 背景／全景圖／圖片／閃爍標語／文字標籤 | 唔顯示該類元素 |
| 全景圖轉動／模糊／漸層 | 停用該效果 |
| 提示文字／自訂音效 | 停用 tooltip／懸停及點擊音效 |
| 網絡內容 | 唔會由互聯網載入 `web:` 圖片同文字 |
| Ctrl+R 重新載入 | 停用快捷鍵 |
| TmCrashes 按鈕 | 隱藏 TmCrashes 嘅掣（有裝 TmCrashes 或 TripleTweaker 先會出現；亦可以喺 JSON 用 `"wrappedButton": "TmCrashes"` 自訂位置） |

設定存喺 `config/custommainmenu.json`，可以直接改檔。**如果同時熄咗「設定按鈕」同 mod，而 Fabric 又冇 Mod Menu，就要改呢個檔先開得返。**

畫面下方亦有「重新載入選單」同「選單資料夾」兩個掣。

## 自訂選單

第一次啟動會產生 `config/CustomMainMenu/mainmenu.json`。格式同原版 mod（1.7–1.12）一樣，舊檔大致可以直接用。改完按選單上嘅重新載入掣或者 Ctrl+R（加 Shift 會連資源包一齊載入）。

- 其他 JSON 檔 = 其他選單，用 `openGui` + `custom.<檔名>` 開啟
- 檔名加 `_auto`／`_small`／`_normal`／`_large` = 只用於該 GUI 縮放（0–3）

頂層分類：`buttons`、`labels`、`images`、`alignments`，以及 `other`（`splash-text`、`panorama`、`background`）。每個元素都用 `posX`、`posY` 同 `alignment`（`top_left`、`center`、`bottom_right`、`button` 等）定位。

```json
{
    "buttons": {
        "server": {
            "text": "入伺服器",
            "tooltip": "play.example.com",
            "posX": -100, "posY": 48, "width": 200, "height": 20,
            "action": { "type": "connectToServer", "ip": "play.example.com", "serverName": "我的伺服器" }
        }
    }
}
```

| `action.type` | 參數 |
|---|---|
| `openGui` | `gui`：`singleplayer`、`multiplayer`、`options`、`languages`、`mods`、`custom.<選單>`、`custommainmenu.config` 等 |
| `openLink` | `link` |
| `loadWorld` | `dirName`（`saves` 入面嘅資料夾名） |
| `connectToServer` | `ip`、`serverName` |
| `openFolder` | `folderName`（只限遊戲資料夾之內） |
| `openModConfig` | `modid` |
| `refresh`、`quit` | – |

文字可用：`#date#` `#time#` `#mcversion#` `#loader#` `#loaderversion#` `#modsloaded#` `#username#`；另支援 `web:<網址>` 同 `file:<資源包內路徑>`（例：`file:mypack:texts/news.txt`）。圖片除咗資源路徑，仲可以用 `web:<網址>`；檔名以 `apng` 結尾就會播動畫。

同原版 mod 嘅分別：遊戲已移除嘅 Snooper 畫面冇得開；`wrappedButton` 除咗舊 id，仲可以寫原版掣嘅文字或 translation key。

## 自行 build

需要 JDK 17、21、25（1.16.5 仲要 JDK 8），只有一份 source，版本差異用 `//#if mc >= 12001 && forge` 呢類註解處理（見 `common.gradle`）。

```bash
./build-all.sh
```

單獨 build 一個：

```bash
./gradlew -p neoforge build -Pmc=26.4.1
```

| 資料夾 | 目標 |
|---|---|
| `fabric` | Fabric 26.x |
| `fabric-legacy` | Fabric 1.16.5–1.21.11 |
| `forge` | Forge 1.21.1 或以上 |
| `forge-legacy` | Forge 1.18.2–1.20.1 |
| `forge-fg6` | Forge 1.16.5（自己有 wrapper，要用 JDK 17 跑：`cd forge-fg6 && ./gradlew build`） |
| `neoforge` | NeoForge |
