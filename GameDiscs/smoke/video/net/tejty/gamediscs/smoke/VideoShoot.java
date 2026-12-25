package net.tejty.gamediscs.smoke;

import static net.tejty.gamediscs.smoke.SmokeTest.*;

import com.mojang.blaze3d.platform.InputConstants;
import java.io.File;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.tejty.gamediscs.client.screen.GamingConsoleScreen;
import net.tejty.gamediscs.games.util.Game;
import net.tejty.gamediscs.games.util.GameStage;

/**
 * Plays the scenes of the introduction video in the real game and records them, see smoke/video/video.py.
 * The games are played by GameBots through the normal keys of the console.
 */
public final class VideoShoot {
    static final int SLOW = 4;
    private static final String OUT = System.getenv("GAMEDISCS_VIDEO");
    private static final String SCENES = System.getenv().getOrDefault("GAMEDISCS_SCENES", "");
    private static final int X = -1888, Y = 103, Z = 578;
    private static final String ALL_DISCS = "flappy_bird slime blocktris tnt_sweeper pong froggie rabbit";
    private static volatile GameBots.Bot bot;
    private static double mouseX = 960, mouseY = 540;

    public static void start() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            GameBots.Bot now = bot;
            if (now != null && screen() instanceof GamingConsoleScreen) {
                try {
                    Game game = game();
                    if (!game.isEmpty()) now.tick(game);
                } catch (Exception e) {
                    e.printStackTrace(System.out);
                }
            }
        });
        Thread thread = new Thread(() -> {
            try {
                run();
                System.out.println("VIDEO OK");
            } catch (Throwable t) {
                System.out.println("VIDEO FAILED");
                t.printStackTrace(System.out);
            }
            System.out.flush();
            Runtime.getRuntime().halt(0);
        }, "video");
        thread.setDaemon(true);
        thread.start();
    }

    private static boolean wanted(String scene) {
        return SCENES.isEmpty() || List.of(SCENES.split(" ")).contains(scene);
    }

    private static void run() throws Exception {
        while (mc() == null) Thread.sleep(100);
        waitFor("game load", () -> mc().isGameLoadFinished() && screen() != null);
        onClient(() -> {
            mc().options.pauseOnLostFocus = false;
            mc().options.tutorialStep = TutorialSteps.NONE;
            mc().options.renderDistance().set(9);
            mc().options.bobView().set(false);
            mc().options.guiScale().set(4);
            CreateWorldScreen.openFresh(mc(), () -> {});
        });
        waitFor("create world screen", () -> screen() instanceof CreateWorldScreen);
        onClient(() -> {
            WorldCreationUiState state = ((CreateWorldScreen) screen()).getUiState();
            state.setName("Video");
            state.setSeed("2024");
            state.setAllowCommands(true);
            state.setGameMode(WorldCreationUiState.SelectedGameMode.CREATIVE);
            var create = CreateWorldScreen.class.getDeclaredMethod("onCreate");
            create.setAccessible(true);
            create.invoke(screen());
        });
        waitFor("world load", () -> mc().level != null && mc().player != null && mc().player.tickCount > 40);
        onClient(() -> setScreen(null));
        for (String rule : new String[]{"advance_time", "advance_weather", "spawn_mobs", "send_command_feedback", "show_advancement_messages", "command_block_output", "show_death_messages"}) {
            server("gamerule minecraft:" + rule + " false");
        }
        server("weather clear", "time set 3000", "recipe give @a *", "advancement grant @a everything", "experience set @a 0 levels", "experience set @a 0 points", "effect give @a saturation infinite 0 true", "kill @e[type=!player]");
        go(X + 0.5, Y + 1, Z - 0.5, 0, 5);
        Thread.sleep(9000);
        server("fill -1895 100 575 -1880 110 605 air replace bee_nest", "kill @e[type=!player]");
        if (wanted("scout")) scout();
        if (wanted("title")) title();
        if (wanted("smelt")) smelt();
        if (wanted("processor")) processor();
        if (wanted("craft")) craft();
        if (wanted("chest")) chest();
        if (wanted("skeleton")) skeleton();
        onClient(() -> {
            mc().options.guiScale().set(5);
            mc().resizeGui();
        });
        server("gamemode creative @a", "effect clear @a");
        for (String scene : ("menu " + ALL_DISCS).split(" ")) if (wanted(scene)) console(scene);
    }

    private static void scout() throws Exception {
        for (int yaw = 0; yaw < 360; yaw += 90) {
            go(X + 0.5, Y, Z - 0.5, yaw, 5);
            shot("scout-" + yaw);
        }
    }

    private static void title() throws Exception {
        server("gamemode spectator @a");
        go(-1906, 122, 562, -75, 16);
        Thread.sleep(6000);
        onClient(() -> mc().gui.hud.toggle());
        try (Recording r = new Recording("title")) {
            look(-75, 16, -30, 12, 22);
        }
        onClient(() -> mc().gui.hud.toggle());
        server("gamemode creative @a");
    }

    /** The end of the long smelting in a furnace of takelava's Silicon Crystal */
    private static void smelt() throws Exception {
        server("gamemode survival @a", "clear @a", "setblock " + X + " " + Y + " " + Z + " furnace[facing=north,lit=true]{Items:[{Slot:0b,id:\"minecraft:quartz_bricks\",count:1},{Slot:1b,id:\"minecraft:coal\",count:8}],"
                + "cooking_time_spent:19952s,cooking_total_time:20000s,lit_time_remaining:900s,lit_total_time:1600s}");
        go(X + 0.5, Y, Z - 1.5, 0, 40);
        try (Recording r = new Recording("smelt")) {
            Thread.sleep(800);
            useBlock(X, Y, Z);
            waitFor("furnace", () -> screen() instanceof AbstractContainerScreen);
            r.mark("open");
            waitFor("smelting", () -> mc().player.containerMenu.getSlot(2).getItem().toString().contains("silicon_crystal"));
            r.mark("done");
            slot(116, 35, 0.8);
            Thread.sleep(5500);
            onClient(() -> mc().player.closeContainer());
        }
        server("setblock " + X + " " + Y + " " + Z + " air", "kill @e[type=item]");
    }

    private static void processor() throws Exception {
        server("gamemode survival @a", "clear @a", "setblock " + X + " " + Y + " " + Z + " crafting_table",
                "item replace entity @a hotbar.0 with takelava:silicon_crystal", "item replace entity @a hotbar.1 with takelava:platinum_nugget 8");
        go(X + 0.5, Y, Z - 1.5, 0, 40);
        onClient(() -> mc().player.getInventory().setSelectedSlot(8));
        Thread.sleep(1500);
        try (Recording r = new Recording("processor")) {
            Thread.sleep(500);
            useBlock(X, Y, Z);
            waitFor("crafting table", () -> screen() instanceof AbstractContainerScreen);
            Thread.sleep(800);
            lay(new int[][][]{{{1, 1}}, {{0, 0}, {1, 0}, {2, 0}, {2, 1}, {2, 2}, {1, 2}, {0, 2}, {0, 1}}}, 0.3);
            r.mark("result");
            slot(124, 35, 0.6);
            Thread.sleep(4500);
            click(1);
            slot(8, 142, 0.6);
            click(1);
            onClient(() -> mc().player.closeContainer());
        }
        onServer(() -> {
            if (count("processor") != 1) throw new IllegalStateException("The processor was not crafted");
        });
        server("setblock " + X + " " + Y + " " + Z + " air", "kill @e[type=item]");
    }

    /** Lays the hotbar items in the cells (column, row) of the crafting table */
    private static void lay(int[][][] cells, double seconds) throws Exception {
        for (int slot = 0; slot < cells.length; slot++) {
            slot(8 + 18 * slot, 142, 0.55);
            click(1);
            for (int[] cell : cells[slot]) {
                slot(30 + 18 * cell[0], 17 + 18 * cell[1], seconds);
                click(cells[slot].length > 1 ? 3 : 1);
            }
        }
    }

    /** The real recipe with real clicks in a crafting table */
    private static void craft() throws Exception {
        server("gamemode survival @a", "clear @a", "setblock " + X + " " + Y + " " + Z + " crafting_table",
                "item replace entity @a hotbar.0 with takelava:strongmetal 2", "item replace entity @a hotbar.1 with gamediscs:display",
                "item replace entity @a hotbar.2 with gamediscs:redstone_circuit 2", "item replace entity @a hotbar.3 with gamediscs:processor",
                "item replace entity @a hotbar.4 with gamediscs:battery 2", "item replace entity @a hotbar.5 with gamediscs:control_pad");
        go(X + 0.5, Y, Z - 1.5, 0, 40);
        onClient(() -> mc().player.getInventory().setSelectedSlot(8));
        Thread.sleep(1500);
        try (Recording r = new Recording("craft")) {
            Thread.sleep(1500);
            useBlock(X, Y, Z);
            waitFor("crafting table", () -> screen() instanceof AbstractContainerScreen);
            Thread.sleep(1200);
            lay(new int[][][]{{{0, 0}, {2, 0}}, {{1, 0}}, {{0, 1}, {2, 1}}, {{1, 1}}, {{0, 2}, {2, 2}}, {{1, 2}}}, 0.45);
            r.mark("result");
            slot(124, 35, 0.8);
            Thread.sleep(3500);
            click(1);
            slot(8, 142, 0.8);
            click(1);
            Thread.sleep(1200);
            onClient(() -> mc().player.closeContainer());
            onClient(() -> mc().player.getInventory().setSelectedSlot(0));
            r.mark("closed");
            Thread.sleep(5000);
        }
        onServer(() -> {
            if (count("gaming_console") != 1) throw new IllegalStateException("The console was not crafted");
        });
        server("setblock " + X + " " + Y + " " + Z + " air");
    }

    /** A dungeon chest with the normal loot table. Looks for a loot seed that gives a disc. */
    private static void chest() throws Exception {
        String at = X + " " + Y + " " + Z;
        int seed = 0;
        for (int i = 1; i < 100 && seed == 0; i++) {
            int n = i;
            server("setblock " + at + " air", "setblock " + at + " chest[facing=north]{LootTable:\"minecraft:chests/simple_dungeon\",LootTableSeed:" + n + "L}");
            // Opening a chest makes the loot
            onServer(() -> {
                var level = mc().getSingleplayerServer().overworld();
                var entity = (net.minecraft.world.level.block.entity.ChestBlockEntity) level.getBlockEntity(new BlockPos(X, Y, Z));
                entity.unpackLootTable(null);
                found = false;
                for (int k = 0; k < entity.getContainerSize(); k++) if (entity.getItem(k).getItem().toString().contains("gamediscs:game_disc")) found = true;
            });
            if (found) seed = n;
        }
        System.out.println("VIDEO chest seed " + seed);
        int n = seed;
        server("clear @a", "setblock " + at + " air", "kill @e[type=item]", "setblock " + at + " chest[facing=north]{LootTable:\"minecraft:chests/simple_dungeon\",LootTableSeed:" + n + "L}");
        server("gamemode survival @a", "item replace entity @a hotbar.0 with gamediscs:gaming_console");
        go(X + 0.5, Y, Z - 1.5, 0, 35);
        // The normal chest, also when the video is made at Christmas
        onClient(() -> {
            var renderer = mc().getBlockEntityRenderDispatcher().getRenderer(mc().level.getBlockEntity(new BlockPos(X, Y, Z)));
            var xmas = renderer.getClass().getDeclaredField("xmasTextures");
            xmas.setAccessible(true);
            xmas.setBoolean(renderer, false);
        });
        Thread.sleep(1500);
        try (Recording r = new Recording("chest")) {
            Thread.sleep(1500);
            useBlock(X, Y, Z);
            waitFor("chest", () -> screen() instanceof AbstractContainerScreen);
            Thread.sleep(2500);
            int[] pos = new int[2];
            onClient(() -> {
                for (var slot : mc().player.containerMenu.slots) {
                    if (slot.index < 27 && slot.getItem().getItem().toString().contains("gamediscs:game_disc")) {
                        pos[0] = slot.x;
                        pos[1] = slot.y;
                    }
                }
            });
            slot(pos[0], pos[1], 1.5);
            r.mark("disc");
            Thread.sleep(7000);
            onClient(() -> mc().player.closeContainer());
        }
        server("setblock " + at + " air", "kill @e[type=item]");
    }

    private static boolean found;

    /** A skeleton shoots at the player and hits the bee between them */
    private static void skeleton() throws Exception {
        server("gamemode survival @a", "clear @a", "effect give @a resistance infinite 4 true", "effect give @a instant_health", "item replace entity @a hotbar.0 with gamediscs:gaming_console");
        server("fill -1890 103 568 -1886 105 578 air", "fill -1890 102 568 -1886 102 578 grass_block");
        go(X + 0.5, Y, Z - 0.5, 180, 4);
        Thread.sleep(2000);
        server("kill @e[type=item]", "execute as @a run attribute @s minecraft:knockback_resistance base set 1", "clear @a", "item replace entity @a hotbar.0 with gamediscs:gaming_console", "difficulty normal", "summon skeleton " + (X + 0.5) + " " + Y + " " + (Z - 8.5) + " {NoAI:1b,attributes:[{id:\"minecraft:movement_speed\",base:0}],Rotation:[0f,0f],PersistenceRequired:1b,equipment:{head:{id:\"minecraft:iron_helmet\"},mainhand:{id:\"minecraft:bow\"}},Tags:[\"gd\"]}",
                "summon bee " + (X + 0.5) + " " + (Y + 1.6) + " " + (Z - 5.5) + " {NoAI:1b,Health:1f,Rotation:[90f,0f],Tags:[\"bee\"]}");
        try (Recording r = new Recording("skeleton")) {
            Thread.sleep(4500);
            server("data merge entity @e[tag=gd,limit=1] {NoAI:0b}");
            waitFor("disc drop", () -> {
                for (var e : mc().level.entitiesForRendering()) if (e.toString().contains("Game Disc")) return true;
                return false;
            });
            r.mark("drop");
            server("execute as @e[tag=gd] run data merge entity @s {NoAI:1b}");
            Thread.sleep(6000);
            server("kill @e[type=arrow]");
            onClient(() -> mc().options.keyUp.setDown(true));
            waitFor("disc", () -> {
                for (int i = 0; i < 36; i++) if (mc().player.getInventory().getItem(i).getItem().toString().contains("game_disc")) return true;
                return false;
            });
            onClient(() -> mc().options.keyUp.setDown(false));
            r.mark("got it");
            Thread.sleep(4000);
        }
        server("kill @e[type=!player]", "difficulty peaceful");
    }

    private static void console(String scene) throws Exception {
        server("clear @a", "item replace entity @a hotbar.0 with gamediscs:gaming_console");
        String[] discs = ALL_DISCS.split(" ");
        for (int i = 0; i < discs.length; i++) server("item replace entity @a hotbar." + (i + 1) + " with gamediscs:game_disc_" + discs[i]);
        go(X + 0.5, Y, Z - 1.5, 0, 5);
        onClient(() -> mc().player.getInventory().setSelectedSlot(0));
        Thread.sleep(1200);
        if (scene.equals("menu")) {
            try (Recording r = new Recording("menu")) {
                Thread.sleep(2500);
                onClient(() -> mc().gameMode.useItem(mc().player, InteractionHand.MAIN_HAND));
                waitFor("console", () -> screen() instanceof GamingConsoleScreen);
                r.mark("open");
                Thread.sleep(3000);
                for (int i = 0; i < 6; i++) {
                    tap(83);
                    Thread.sleep(900);
                }
                Thread.sleep(3000);
            }
            onClient(() -> setScreen(null));
            return;
        }
        onClient(() -> mc().gameMode.useItem(mc().player, InteractionHand.MAIN_HAND));
        waitFor("console", () -> screen() instanceof GamingConsoleScreen);
        int index = List.of(discs).indexOf(scene);
        GameBots.Bot player = GameBots.create(scene);
        for (int i = 0; i < index; i++) tap(83);
        tap(257);
        // Warm up at full speed until there is something to see
        exec("xdotool", "mousemove", "1919", "1079");
        server("tick rate 60");
        bot = player;
        long end = System.currentTimeMillis() + 150_000;
        while (!done(() -> player.ready(gameNow()))) {
            if (System.currentTimeMillis() > end) throw new IllegalStateException(scene + " is not ready");
            Thread.sleep(50);
        }
        GameBots.log = null;
        try (Recording r = new Recording(scene)) {
            GameBots.log = r::mark;
            Thread.sleep((long) (player.seconds() * 1000 * SLOW));
            if (scene.equals("rabbit")) {
                bot = null; // The rabbit runs into the next cactus
                onClient(() -> key(32, false));
                waitFor("game over", () -> gameNow().stage == GameStage.DIED);
                r.mark("died");
                Thread.sleep(4000L * SLOW);
            }
            GameBots.log = null;
        }
        bot = null;
        onClient(() -> setScreen(null));
    }

    private static Game gameNow() {
        try {
            return game();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static boolean done(BooleanSupplier condition) throws Exception {
        boolean[] result = new boolean[1];
        onClient(() -> result[0] = condition.getAsBoolean());
        return result[0];
    }

    /** Must be called on the client thread */
    static void key(int key, boolean down) {
        KeyEvent event = new KeyEvent(switch (key) { // The bots use the old key codes
            case 87 -> InputConstants.KEY_W;
            case 83 -> InputConstants.KEY_S;
            case 65 -> InputConstants.KEY_A;
            case 68 -> InputConstants.KEY_D;
            case 32 -> InputConstants.KEY_SPACE;
            default -> InputConstants.KEY_RETURN;
        }, 0, 0, false);
        if (screen() == null) return;
        if (down) screen().keyPressed(event);
        else screen().keyReleased(event);
    }

    private static void tap(int code) throws Exception {
        onClient(() -> key(code, true));
        Thread.sleep(350);
        onClient(() -> key(code, false));
    }

    private static void server(String... commands) throws Exception {
        onServer(() -> {
            var server = mc().getSingleplayerServer();
            for (String c : commands) server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), c);
        });
    }

    private static void go(double x, double y, double z, float yaw, float pitch) throws Exception {
        server("tp @a " + x + " " + y + " " + z + " " + yaw + " " + pitch);
        Thread.sleep(1500);
    }

    private static void useBlock(int x, int y, int z) throws Exception {
        onClient(() -> mc().gameMode.useItemOn(mc().player, InteractionHand.MAIN_HAND,
                new BlockHitResult(new Vec3(x + 0.5, y + 0.5, z), Direction.NORTH, new BlockPos(x, y, z), false)));
    }

    private static void look(float yaw, float pitch, float toYaw, float toPitch, double seconds) throws Exception {
        long start = System.nanoTime();
        double u = 0;
        while (u < 1) {
            u = Math.min(1, (System.nanoTime() - start) / 1e9 / seconds);
            double e = u;
            onClient(() -> {
                mc().player.setYRot((float) (yaw + (toYaw - yaw) * e));
                mc().player.setXRot((float) (pitch + (toPitch - pitch) * e));
            });
            Thread.sleep(15);
        }
    }

    /** Moves the real mouse to a slot, position as in the texture of the container */
    private static void slot(int x, int y, double seconds) throws Exception {
        double[] corner = new double[2];
        onClient(() -> {
            for (String[] f : new String[][]{{"leftPos", "0"}, {"topPos", "1"}}) {
                var field = AbstractContainerScreen.class.getDeclaredField(f[0]);
                field.setAccessible(true);
                corner[Integer.parseInt(f[1])] = field.getInt(screen());
            }
        });
        double scale = mc().getWindow().getGuiScale();
        double toX = (corner[0] + x + 8) * scale, toY = (corner[1] + y + 8) * scale, fromX = mouseX, fromY = mouseY;
        long start = System.nanoTime();
        double u = 0;
        while (u < 1) {
            u = Math.min(1, (System.nanoTime() - start) / 1e9 / seconds);
            double e = u * u * (3 - 2 * u);
            mouseX = fromX + (toX - fromX) * e;
            mouseY = fromY + (toY - fromY) * e;
            exec("xdotool", "mousemove", "" + (int) mouseX, "" + (int) mouseY);
            Thread.sleep(20);
        }
        Thread.sleep(120);
    }

    private static void click(int button) throws Exception {
        exec("xdotool", "mousedown", "" + button);
        Thread.sleep(180);
        exec("xdotool", "mouseup", "" + button);
        Thread.sleep(180);
    }

    private static void exec(String... command) throws Exception {
        new ProcessBuilder(command).inheritIO().start().waitFor();
    }

    /** Records the screen while the game runs SLOW times slower */
    private static final class Recording implements AutoCloseable {
        private final String name;
        private final Process process;
        private final long start;

        Recording(String name) throws Exception {
            this.name = name;
            server("tick rate " + 20 / SLOW);
            Thread.sleep(300);
            process = new ProcessBuilder("ffmpeg", "-loglevel", "error", "-y", "-f", "x11grab", "-framerate", "15", "-video_size", "1920x1080", "-i", System.getenv("DISPLAY"),
                    "-c:v", "libx264", "-preset", "ultrafast", "-crf", "12", OUT + "/" + name + ".mkv").redirectErrorStream(true).redirectOutput(new File(OUT, name + ".log")).start();
            start = System.currentTimeMillis() + 400;
            Thread.sleep(800);
        }

        /** Prints the second of the film, for the edit */
        void mark(String what) {
            System.out.println(String.format("VIDEO %s %.1f %s", name, (System.currentTimeMillis() - start) / 1000.0 / SLOW, what));
        }

        @Override
        public void close() throws Exception {
            mark("end");
            process.getOutputStream().write('q');
            process.getOutputStream().close();
            process.waitFor();
            server("tick rate 20");
        }
    }
}
