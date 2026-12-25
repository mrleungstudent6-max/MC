TITLE = [(585, "Game Discs", 150, "gold"), (720, "7 retro games on a handheld console, inside Minecraft", 56, "white"),
         (800, "在 Minecraft 裡用掌上遊戲機玩 7 款小遊戲", 44, "white")]
END = [(560, "Game Discs 0.3.2", 110, "gold"), (680, "Minecraft 1.21.11 · 26.1.2 · 26.2 · 26.3 · 26.4.1", 54, "white"),
       (755, "Fabric · NeoForge · Forge", 50, "white"), (835, "CurseForge Project ID 1902585", 44, "gold"),
       (915, "Original mod by Tejty  |  原作者 Tejty", 34, "white"),
       (965, "Filmed on 1.21.11 Fabric. The games are played by a bot.  |  影片使用 1.21.11 Fabric 版拍攝，遊戲由程式操作", 25, "white"),
       (1015, "NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.", 22, "white")]
FILM = [
    ("title", .2, 4.5, "card", TITLE),
    ("craft", .2, 7.9, "caption", [(0, 6.7, "Craft the Gaming Console from 6 kinds of parts", "用 6 種材料合成遊戲機"),
                                   (6.7, 9, "Now you need some Game Discs", "接著要找遊戲碟")]),
    ("chest", .2, 3.0, "caption", [(0, 4, "Find discs in dungeon chests and other loot chests", "在地牢和其他戰利品寶箱找到遊戲碟")]),
    ("skeleton", .4, 5.4, "caption", [(0, 6, "Or let a skeleton kill a bee, slime, frog or rabbit", "或者讓骷髏殺死蜜蜂、史萊姆、青蛙或兔子")]),
    ("menu", .5, 3.4, "sides", ("gaming_console", "7 games", "7 款遊戲", [("Right-click to open", "右鍵打開")], [("Choose: W / S", "選擇：W / S"), ("Start: SPACE or ENTER", "開始：空白鍵或 Enter")])),
    ("flappy_bird", 3.0, 3.8, "sides", ("flappy_bird", "Flappy Bee", "飛翔蜜蜂", [("Fly through the gaps", "穿過水管")], [("Flap: SPACE", "拍翼：空白鍵")])),
    ("slime", 6.1, 3.9, "sides", ("slime", "Slime", "史萊姆", [("Eat apples and grow", "吃蘋果，愈來愈長")], [("Turn: W A S D", "轉向：W A S D")])),
    ("blocktris", 8.6, 4.6, "sides", ("blocktris", "Blocktris", "方塊堆疊", [("Fill lines to clear them", "填滿一行就消除")], [("Drop: SPACE", "落下：空白鍵"), ("Hold: ENTER", "保留：Enter")])),
    ("tnt_sweeper", .8, 3.8, "sides", ("tnt_sweeper", "TNT Sweeper", "踩地雷", [("Dig, but avoid the TNT", "挖開方格，避開 TNT")], [("Dig: SPACE", "挖開：空白鍵"), ("Flag: ENTER", "插旗：Enter")])),
    ("pong", 2.0, 3.9, "sides", ("pong_no_anim", "Pong", "乒乓", [("First to 10 points wins", "先得 10 分勝出")], [("Move: W / S", "移動：W / S")])),
    ("froggie", 6.0, 4.6, "sides", ("froggie", "Froggie", "青蛙過河", [("Cross the rails and the river", "越過路軌和河流")], [("Jump: W A S D", "跳躍：W A S D")])),
    ("rabbit", 3.0, 6.2, "sides", ("rabbit", "Rabbit", "兔子跑酷", [("Jump over the cacti", "跳過仙人掌"), ("Beat your best score!", "打破最高分！")], [("Jump: SPACE", "跳躍：空白鍵")])),
    ("title", .4, 5.0, "card", END),
]
