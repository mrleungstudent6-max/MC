# Game Discs 移植版

[Tejty/GameDiscs](https://github.com/Tejty/GameDiscs) 0.3.2 嘅非官方移植，原作者 Tejty、Theshadow_lp，MIT license（見 `LICENSE`）。

基於上游 `neoforge-1.21.6` branch 嘅 commit `ac5fda7`；Fabric 嘅 loot 做法跟上游 `fabric-1.21.6`。

喺 Minecraft 入面整部遊戲機，放隻 Game Disc 入背包就玩到：Flappy Bee、Slime、Blocktris、Tnt Sweeper、Pong、Froggie、Rabbit。

操作：WASD 移動，Space／Enter 係動作掣，R 重新開始，Q 返回／閂機。

## 支援版本同測試狀態

| Minecraft | Fabric | NeoForge | Forge | Java |
|---|---|---|---|---|
| 1.21.11 | 只 build 到 | 只 build 到 | 只 build 到 | 21 |
| 26.1.2 | ✔ 測試通過 | 只 build 到 | 未完成 | 25 |
| 26.2 | ✔ 測試通過 | 只 build 到 | 只 build 到 | 25 |
| 26.3 | ✔ 測試通過，jar 重新砌緊 | 測試緊，jar 重新砌緊 | 測試緊，jar 重新砌緊 | 25 |
| 26.4.1 | ✔ 測試通過 | 只 build 到 | 只 build 到 | 25 |

「只 build 到」即係 compile 成功、有 jar，但未喺遊戲入面試過。Jar 喺 `dist/`，Fabric 版需要 Fabric API。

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
- 冇包上游嘅 datagen code，生成咗嘅 JSON 直接放入 resources

## 自動測試

```bash
./gradlew :26.4.1:fabric:runClient -Pmc=26.4.1 -Ploader=fabric -Psmoke
```

會自動開遊戲同一個平地世界，玩晒 7 隻遊戲，檢查最高分有冇儲存到 server、寶箱同怪物會唔會掉 Game Disc、合成表有冇載入，再影相到 `versions/<版本>/<loader>/run/smoke/screenshots/`。
