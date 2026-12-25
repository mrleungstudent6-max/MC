# Player Animator 移植版

[KosmX/minecraftPlayerAnimator](https://github.com/KosmX/minecraftPlayerAnimator) 2.0.5 嘅非官方移植，原作者 KosmX，MIT license（見 `LICENSE`）。

基於上游 `1.21.4` branch 嘅 commit `014205c1323c09fc7424a77ccd4fd83460be390c`。

## 支援版本

| Minecraft | Fabric | NeoForge | Forge | Java |
|---|---|---|---|---|
| 1.21.4 | ✔ | 21.4.161 | 54.1.22 | 21 |
| 1.21.11 | ✔ | 21.11.48 | 61.2.6 | 21 |
| 26.1.2 | ✔ | 26.1.2.130 | 64.1.8 | 25 |
| 26.2 | ✔ | 26.2.0.95 | 65.1.10 | 25 |
| 26.3 | ✔ | 26.3.0.119 | 66.1.13 | 25 |
| 26.4.1 | ✔ | 26.4.1.5-beta | 68.0.2 | 25 |

上面係 build 同測試用嘅 loader 版本。Fabric 版需要 Fabric API。

砌好嘅 jar 喺 `dist/`，檔名係 `<Loader><minecraft>-PlayerAnimator-2.0.5_projectid-1903132.jar`。放入 `mods/` 就得，揀返啱 loader 同遊戲版本嗰個。

呢個主要係畀其他 mod 用嘅 library，平時唔會自己播動畫。想即刻試效果，可以用下面嘅示範動畫。

## 示範動畫

呢個移植版加咗 7 個內置動畫（上游冇），喺遊戲入面打指令就播到。按 F5 轉第三人稱睇：

| 指令 | 效果 |
|---|---|
| `/playeranimator wave` | 揮手 |
| `/playeranimator dance` | 跳舞 |
| `/playeranimator flip` | 後空翻 |
| `/playeranimator slash` | 揮劍（第一人稱都睇到） |
| `/playeranimator cheer` | 歡呼 |
| `/playeranimator sit` | 坐低 |
| `/playeranimator cast` | 雙手施法（第一人稱都睇到） |
| `/playeranimator stop` | 停止 |

動畫名後面可以加 `mirror`（左右反轉）或者 `slow`（半速），例如 `/playeranimator slash mirror`。

- 係 client 指令，唔使開作弊，但**只有自己睇到**，多人遊戲入面其他玩家見唔到。
- 純粹外觀，唔會郁到 hitbox 或者攻擊。
- 用指令之前唔會掂到玩家嘅動畫。
- 其他 mod 都可以用：ID 係 `playeranimator:demo_wave` 咁樣。


## Build

要 JDK 25；build 1.21.x 仲要 JDK 21，Forge 1.21.x 要埋 JDK 8，全部要自己裝好。

```bash
./gradlew dist
```

一次過砌 18 個好耐，平時揀版本／loader 就得：

```bash
./gradlew dist -Pmc=26.4.1 -Ploader=fabric
```

跑 core library 嘅 unit test：

```bash
./gradlew :coreLib:test -Pmc=26.4.1 -Ploader=fabric
```

## 目錄

- `coreLib/`：同 Minecraft 無關嘅動畫核心，冇改過上游 code
- `shared/`：1.21.11 → 26.4.1 共用嘅 code，同每個 loader 嘅 entrypoint／metadata
- `shared/demo/`：示範動畫同指令，所有版本共用
- `versions/<版本>/`：嗰個版本先有嘅 mixin。同 `shared/` 撞 path 嘅話，用 `versions/` 嗰個
- `versions/1.21.4/common`：1.21.4 係舊 render 系統，所以自己有一整份
- `buildscripts/`：每個 loader 嘅 Gradle script
- `smoke/`：自動測試用嘅 mod（見下面），唔會入 release jar

## 同上游嘅分別

- **API**：`dev.kosmx.playerAnim.api`、`core`、`minecraftApi` 嘅 class 同 method 冇變。唯一分別係 1.21.11 開始 Mojang 將 `ResourceLocation` 改名做 `Identifier`，用到呢個 type 嘅 method 都跟住改。
- **Render 系統（1.21.9+）**：Minecraft 而家係先抽取 render state、再遲啲先至畫，所以「第一人稱 pass」同 partial tick 改為存入 `AvatarRenderState`。
- **加返 Forge**，上游呢個 branch 只有 Fabric 同 NeoForge。1.21.4 嘅 Forge 未有 MixinExtras，所以包咗入 jar。
- 修正 `FirstPersonConfiguration` 嘅 `showLeftItem`／`showRightItem`／`showArmor` 喺第一人稱冇效（所有版本）。
- 修正播完第一人稱動畫之後，原版空手可能會隱形（所有版本）。
- 加咗示範動畫同 `/playeranimator` 指令。Fabric 版因此多咗用 Fabric API 嘅 `fabric-command-api-v2`。
- 唔再用 Architectury 同 bendy-lib。

## 自動測試

`-Psmoke` 會將測試 mod 一齊 compile 入去。佢會開遊戲、開一個平地世界、播動畫，用指令播晒示範動畫，再影 12 張相到 `versions/<版本>/<loader>/run/smoke/screenshots/`，然後自動閂遊戲：

```bash
./gradlew :26.4.1:fabric:runClient -Pmc=26.4.1 -Ploader=fabric -Psmoke
```

影嘅嘢有：第三人稱姿勢、護甲、鞘翅、披風、手持物品、示範動畫，同第一人稱（原版手、`THIRD_PERSON_MODEL`、護甲、隱藏物品、空手）。

### 測試結果（2026-12-25）

- 18 個組合全部 compile 到，上面嘅自動測試全部通過，截圖喺版本之間一致
- coreLib unit test 通過
- **L3：18 個 release jar 全部 PASS**。用官方 installer 裝 dedicated server 同 client，兩邊都放同一個 release jar，client 連入 server，打指令播晒 7 個動畫（加 `mirror`、`slow`、`stop`）、死後重生再播、第一人稱，最後正常閂 server
- 已知：Forge 1.21.11 開 client 時 log 會有一句 `pack metadata` ERROR（`supported_formats`），唔影響功能
- Fabric 1.21.4、1.21.11 嘅 release jar（remap 後）喺正式環境入到世界，打指令播到示範動畫。26.x 冇混淆，唔使 remap

未測試：同其他 mod（Better Combat、Emotecraft、shader 等）一齊用、兩個或以上玩家同時連線、淨係一邊有裝 mod。
