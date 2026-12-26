# Game Discs 移植版

[Tejty/GameDiscs](https://github.com/Tejty/GameDiscs) 0.3.2 嘅非官方移植，原作者 Tejty、Theshadow_lp，MIT license（見 `LICENSE`）。

基於上游 `neoforge-1.21.6` branch 嘅 commit `ac5fda7`；Fabric 嘅 loot 做法跟上游 `fabric-1.21.6`。

喺 Minecraft 入面整部遊戲機，放隻 Game Disc 入背包就玩到：Flappy Bee、Slime、Blocktris、Tnt Sweeper、Pong、Froggie、Rabbit。

操作：WASD 移動，Space／Enter 係動作掣，R 重新開始，Q 返回／閂機。

## 合成要裝 takelava

6 個合成配方由 0.3.3 起要用 LavaStackableFuelHotObsidian（mod ID `takelava`，CurseForge Project ID 1595380）嘅材料。**冇裝 takelava 就合成唔到任何嘢**，只可以用創造模式或者指令攞；寶箱同怪物照樣會掉 Game Disc。

| 物品 | takelava 材料 |
|---|---|
| Gaming Console | 2 個 `takelava:strongmetal`（代替鐵錠） |
| Battery | `takelava:strong_copper`（代替銅錠） |
| Processor | 1 個 `takelava:silicon_crystal` 加 8 粒 `takelava:platinum_nugget` |
| Redstone Circuit、Display、Control Pad | 材料冇變，但一樣要裝咗 takelava 先合成到 |

## 支援版本

| Minecraft | Fabric | NeoForge | Forge | Java |
|---|---|---|---|---|
| 1.21.11 | ✔ | 21.11.48 | 61.2.6 | 21 |
| 26.1.2 | ✔ | 26.1.2.130 | 64.1.8 | 25 |
| 26.2 | ✔ | 26.2.0.95 | 65.1.10 | 25 |
| 26.3 | ✔ | 26.3.0.119 | 66.1.13 | 25 |
| 26.4.1 | ✔ | 26.4.1.5-beta | 68.0.2 | 25 |

上面係 build 同測試用嘅 loader 版本。Fabric 版需要 Fabric API。Jar 喺 `dist/`，揀返啱 loader 同遊戲版本嗰個放入 `mods/`。

## Build

要 JDK 25；build 1.21.11 仲要 JDK 21，Forge 1.21.11 要埋 JDK 8，全部要自己裝好。

```bash
./gradlew dist
```

揀版本／loader 會快好多：

```bash
./gradlew dist -Pmc=26.4.1 -Ploader=fabric
```

## 目錄

- `shared/common/`：所有版本同 loader 共用嘅 code 同 assets
- `shared/<loader>/`：每個 loader 嘅 entrypoint、網絡、loot、metadata
- `versions/<版本>/`：嗰個版本先有嘅 code。同 `shared/` 撞 path 嘅話，用 `versions/` 嗰個
- `buildscripts/`：每個 loader 嘅 Gradle script
- `smoke/`：自動測試用嘅 mod，唔會入 release jar

## 同上游嘅分別

- 修正 Flappy Bee 嘅分數睇唔到（1.21.6 開始，文字顏色冇 alpha 就係透明）
- 遊戲機揸喺副手都會儲存最高分（上游只睇主手）
- 修正非英文語言嘅 Pong 冇名（翻譯 key 寫錯）
- 放開按鍵唔會再當成撳多一次
- 修正 NeoForge／Forge 寶箱掉碟機率：上游檢查咗兩次，30% 變咗約 9%
- 冇包上游嘅 datagen code，生成咗嘅 JSON 直接放入 resources

## 自動測試

```bash
./gradlew :26.4.1:fabric:runClient -Pmc=26.4.1 -Ploader=fabric -Psmoke
```

會自動開遊戲同一個平地世界，玩晒 7 隻遊戲，檢查最高分有冇儲存到 server、寶箱同怪物會唔會掉 Game Disc、合成表有冇載入，再影相到 `versions/<版本>/<loader>/run/smoke/screenshots/`。

26.3 開始要喺冇 GPU 嘅機跑測試，可能要加 `SDL_VIDEO_FORCE_EGL=1`。

Dedicated server 測試（最後嘅 takelava jar 可以唔俾，即係測「冇裝」）：

```bash
python3 smoke/dedicated.py <server 資料夾> . 26.4.1 fabric 25600 <takelava jar>
```

`-Ptakelava` 會 build 一個只有嗰 4 件物品嘅測試模組，唔係正式 jar。

### 介紹影片

`smoke/video/` 用 Fabric 26.4.1 自動拍攝同剪接 約 68 秒介紹影片，遊戲由程式撳掣玩。`versions/26.4.1/fabric/run/mods/` 要有真嘅 takelava jar。需要 Xvfb、xdotool、ffmpeg、Pillow 同 Noto Sans CJK：

```bash
GAMEDISCS_VIDEO=/tmp/video xvfb-run -a -s "-screen 0 1920x1080x24" ./gradlew :26.4.1:fabric:runClient -Pmc=26.4.1 -Ploader=fabric -Psmoke -Pvideo
```

```bash
python3 smoke/video/video.py /tmp/video
```

英文配音用 Kokoro（合成人聲，Apache 2.0）喺本機生成，需要嘅檔案寫喺 `voice.py` 開頭：

```bash
python3 smoke/video/voice.py /tmp/video <kokoro 資料夾>
```

視窗要係 1920x1080：喺 `run/options.txt` 設定 `overrideWidth` 同 `overrideHeight`。重拍後要按 log 入面嘅時間更新 `video_film.py`。

### 測試結果（2026-12-25）

- 0.3.3 全部 15 個 jar 都通過 L3（`smoke/dedicated.py`），每個分「有 takelava」同「冇 takelava」各測一次，共 30 次。server 行正式 release jar，dev client 連入去玩晒 7 隻遊戲，再核對最高分、副手、重連後存檔、寶箱同怪物掉落
- 有 takelava：6 個配方喺 crafter 真係合成到，舊配方合成唔到。冇 takelava：全部合成唔到，指令仍然攞到遊戲機
- 只有 Fabric 26.4.1 用真嘅 takelava 1.5.0b 測；其餘 14 個用 `-Ptakelava` build 出嚟、物品 ID 一樣嘅測試模組代替

未測試：真人喺多人伺服器玩、同 takelava 以外嘅 mod 一齊用、其他 release jar 喺正式 launcher（client 端）行。
