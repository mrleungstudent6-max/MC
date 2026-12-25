package net.tejty.gamediscs.smoke;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.InputConstants;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.world.item.ItemStack;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.tejty.gamediscs.client.screen.GamingConsoleScreen;
import net.tejty.gamediscs.games.util.Game;
import net.tejty.gamediscs.games.util.GameStage;
import net.tejty.gamediscs.item.ItemRegistry;
import net.tejty.gamediscs.item.custom.GameDiscItem;
import net.tejty.gamediscs.item.custom.GamingConsoleItem;

/**
 * Starts a flat world, plays every game, checks the best score and the loot, saves screenshots, then stops the game.
 * Only compiled with -Psmoke. Prints "SMOKE OK" or "SMOKE FAILED". Uses reflection where the Minecraft versions are different.
 */
public final class SmokeTest {
    public static void start() {
        Thread thread = new Thread(() -> {
            int exit = 1;
            try {
                run();
                System.out.println("SMOKE OK");
                exit = 0;
            } catch (Throwable t) {
                System.out.println("SMOKE FAILED");
                t.printStackTrace(System.out);
            }
            System.out.flush();
            Runtime.getRuntime().halt(exit);
        }, "smoke-test");
        thread.setDaemon(true);
        thread.start();
    }

    private static void run() throws Exception {
        while (mc() == null) Thread.sleep(100); // NeoForge loads the mods before the game
        waitFor("game load", () -> mc().isGameLoadFinished() && screen() != null);
        onClient(() -> {
            mc().options.pauseOnLostFocus = false;
            mc().options.tutorialStep = TutorialSteps.NONE;
            mc().options.renderDistance().set(3);
        });
        String address = System.getenv("GAMEDISCS_SERVER");
        if (address != null) {
            remote(address);
            return;
        }
        onClient(() -> {
            for (Method m : CreateWorldScreen.class.getMethods()) {
                if (m.getName().equals("testWorld")) {
                    m.invoke(null, mc(), m.getParameterTypes()[1] == Runnable.class ? (Runnable) () -> {} : screen());
                }
            }
        });
        waitFor("create world screen", () -> screen() instanceof CreateWorldScreen);
        onClient(() -> {
            Method create = CreateWorldScreen.class.getDeclaredMethod("onCreate");
            create.setAccessible(true);
            create.invoke(screen());
        });
        onClient(() -> {
            if (screen() instanceof ConfirmScreen) { // Experimental world warning
                Field callback = ConfirmScreen.class.getDeclaredField("callback");
                callback.setAccessible(true);
                ((BooleanConsumer) callback.get(screen())).accept(true);
            }
        });
        waitFor("world load", () -> mc().level != null && mc().player != null && mc().player.tickCount > 60);
        onClient(() -> setScreen(null));
        ServerPlayer player = mc().getSingleplayerServer().getPlayerList().getPlayers().get(0);
        onServer(() -> {
            player.getInventory().setItem(0, new ItemStack(ItemRegistry.GAMING_CONSOLE.get()));
            int slot = 1;
            for (var disc : java.util.List.of(ItemRegistry.GAME_DISC_FLAPPY_BIRD, ItemRegistry.GAME_DISC_SLIME, ItemRegistry.GAME_DISC_BLOCKTRIS,
                    ItemRegistry.GAME_DISC_TNT_SWEEPER, ItemRegistry.GAME_DISC_PONG, ItemRegistry.GAME_DISC_FROGGIE, ItemRegistry.GAME_DISC_RABBIT)) {
                player.getInventory().setItem(slot++, new ItemStack(disc.get()));
            }
        });
        play(player);
        loot(player);
        recipes();
    }

    /** Player is null on a dedicated server */
    private static void play(ServerPlayer player) throws Exception {
        onClient(() -> mc().player.getInventory().setSelectedSlot(0));
        waitFor("items", () -> mc().player.getMainHandItem().getItem() instanceof GamingConsoleItem
                && mc().player.getInventory().getItem(7).getItem() instanceof GameDiscItem);
        shot("1-items");
        onClient(() -> mc().gameMode.useItem(mc().player, InteractionHand.MAIN_HAND));
        waitFor("console screen", () -> screen() instanceof GamingConsoleScreen);
        shot("2-select-game");
        for (int i = 0; i < 7; i++) {
            press(InputConstants.KEY_RETURN); // Enter: start the selected game
            Game game = game();
            String name = game.getClass().getSimpleName();
            if (game.isEmpty()) throw new IllegalStateException("No game started");
            Thread.sleep(700);
            press(InputConstants.KEY_SPACE);
            waitFor(name + " playing", () -> game.stage == GameStage.PLAYING);
            Thread.sleep(300);
            press(InputConstants.KEY_W);
            press(InputConstants.KEY_D);
            shot("3-" + (i + 1) + "-" + name, 150);
            int score = 10 + i;
            onClient(() -> {
                game.score = score;
                game.die();
            });
            waitFor(name + " best score", () -> GamingConsoleItem.getBestScore(mc().player.getMainHandItem(), name, mc().player) == score);
            if (player != null) onServer(() -> {
                if (GamingConsoleItem.getBestScore(player.getMainHandItem(), name, player) != score) throw new IllegalStateException("Score not saved on the server");
            });
            if (i == 0) shot("4-game-over");
            press(InputConstants.KEY_Q); // Q: back to the menu
            press(InputConstants.KEY_S); // S: next game
        }
        press(InputConstants.KEY_Q);
        waitFor("console closed", () -> screen() == null);
    }

    /**
     * Plays on a dedicated server. smoke/dedicated.py gives the items and checks the server side.
     */
    private static void remote(String address) throws Exception {
        connect(address);
        play(null);
        System.out.println("SMOKE REMOTE MAINHAND");
        waitFor("console in the offhand", () -> mc().player.getMainHandItem().isEmpty() && mc().player.getOffhandItem().getItem() instanceof GamingConsoleItem);
        onClient(() -> mc().gameMode.useItem(mc().player, InteractionHand.OFF_HAND));
        waitFor("offhand console screen", () -> screen() instanceof GamingConsoleScreen);
        press(InputConstants.KEY_RETURN);
        Game game = game();
        onClient(() -> {
            game.score = 99;
            game.die();
        });
        waitFor("offhand best score", () -> GamingConsoleItem.getBestScore(mc().player.getOffhandItem(), "FlappyBirdGame", mc().player) == 99);
        onClient(() -> setScreen(null));
        System.out.println("SMOKE REMOTE OFFHAND");
        waitFor("kick", () -> mc().level == null);
        Thread.sleep(1000);
        connect(address);
        waitFor("best score after the reconnect", () -> GamingConsoleItem.getBestScore(mc().player.getOffhandItem(), "FlappyBirdGame", mc().player) == 99);
        System.out.println("SMOKE REMOTE RECONNECTED");
        waitFor("end of the server checks", () -> mc().level == null);
    }

    private static void connect(String address) throws Exception {
        onClient(() -> net.minecraft.client.gui.screens.ConnectScreen.startConnecting(new net.minecraft.client.gui.screens.TitleScreen(), mc(),
                net.minecraft.client.multiplayer.resolver.ServerAddress.parseString(address),
                new net.minecraft.client.multiplayer.ServerData("test", address, net.minecraft.client.multiplayer.ServerData.Type.OTHER), false, null));
        waitFor("join", () -> mc().level != null && mc().player != null && mc().player.tickCount > 40);
        onClient(() -> setScreen(null));
    }

    private static void loot(ServerPlayer player) throws Exception {
        onServer(() -> {
            int discs = 0; // The chance is 30%, so about 120
            for (int i = 0; i < 400; i++) {
                command("clear @a"); // A full inventory would drop the discs
                command("loot give @a loot minecraft:chests/simple_dungeon");
                discs += count("game_disc");
            }
            System.out.println("SMOKE discs in 400 chests: " + discs);
            if (discs < 85 || discs > 155) throw new IllegalStateException(discs + " discs in 400 chests");
            command("summon minecraft:skeleton ~ ~5 ~ {NoAI:1b,Tags:[\"gd\"]}");
        });
        String[][] mobs = {{"bee", "flappy_bird"}, {"slime", "slime"}, {"frog", "froggie"}, {"rabbit", "rabbit"}};
        for (String[] mob : mobs) {
            onServer(() -> {
                command("clear @a");
                command("summon minecraft:" + mob[0] + " ~ ~8 ~ {NoAI:1b}");
            });
            Thread.sleep(300);
            onServer(() -> command("execute as @e[tag=gd] run loot give @a kill @e[type=minecraft:" + mob[0] + ",limit=1]"));
            onServer(() -> {
                if (count("game_disc_" + mob[1]) != 1) throw new IllegalStateException(mob[0] + " killed by a skeleton dropped " + count("game_disc") + " discs");
                command("clear @a");
                command("execute as @a run loot give @a kill @e[type=minecraft:" + mob[0] + ",limit=1]");
                if (count("game_disc") != 0) throw new IllegalStateException(mob[0] + " killed by a player dropped a disc");
            });
            System.out.println("SMOKE done: loot of " + mob[0]);
        }
    }

    private static void recipes() throws Exception {
        boolean expected = net.minecraft.core.registries.BuiltInRegistries.ITEM.keySet().stream().anyMatch(id -> id.toString().equals("takelava:strongmetal"));
        onServer(() -> {
            for (String id : new String[]{"battery", "control_pad", "display", "gaming_console", "processor", "redstone_circuit"}) {
                boolean found = mc().getSingleplayerServer().getRecipeManager().getRecipes().stream().anyMatch(r -> r.id().toString().contains("gamediscs:" + id));
                if (found != expected) throw new IllegalStateException("Recipe " + id + ": " + found + ", takelava: " + expected);
            }
        });
        System.out.println("SMOKE done: recipes");
    }

    static int count(String name) {
        var server = mc().getSingleplayerServer();
        var player = server.getPlayerList().getPlayers().get(0);
        int count = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).getItem().toString().contains("gamediscs:" + name)) count++;
        }
        return count;
    }

    static void command(String command) {
        var server = mc().getSingleplayerServer();
        server.getCommands().performPrefixedCommand(server.getPlayerList().getPlayers().get(0).createCommandSourceStack()
                .withPermission(net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS), command);
    }

    static void press(int key) throws Exception {
        onClient(() -> {
            var constructor = KeyEvent.class.getConstructors()[0];
            Object event = constructor.getParameterCount() == 3 ? constructor.newInstance(key, 0, 0) : constructor.newInstance(key, 0, 0, false);
            screen().keyPressed((KeyEvent) event);
            if (screen() != null) screen().keyReleased((KeyEvent) event);
        });
    }

    static Game game() throws Exception {
        Field field = GamingConsoleScreen.class.getDeclaredField("game");
        field.setAccessible(true);
        return (Game) field.get(screen());
    }

    static void onServer(Action action) throws Exception {
        CompletableFuture.runAsync(() -> {
            try {
                action.run();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }, r -> mc().getSingleplayerServer().execute(r)).get(60, TimeUnit.SECONDS);
    }

    static Minecraft mc() {
        return Minecraft.getInstance();
    }

    static void waitFor(String what, BooleanSupplier condition) throws Exception {
        long end = System.currentTimeMillis() + 90_000;
        while (true) {
            try {
                if (CompletableFuture.supplyAsync(condition::getAsBoolean, r -> mc().execute(r)).get(20, TimeUnit.SECONDS)) break;
            } catch (java.util.concurrent.TimeoutException e) {
                // Minecraft.disconnect drops all waiting tasks, also this question: ask again
            }
            if (System.currentTimeMillis() > end) throw new IllegalStateException("Timeout: " + what);
            Thread.sleep(100);
        }
        System.out.println("SMOKE done: " + what);
    }

    interface Action {
        void run() throws Exception;
    }

    static void onClient(Action action) throws Exception {
        CompletableFuture.runAsync(() -> {
            try {
                action.run();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }, r -> mc().execute(r)).get(60, TimeUnit.SECONDS);
    }

    static void shot(String name) throws Exception {
        shot(name, 1500); // slow software rendering
    }

    static void shot(String name, int wait) throws Exception {
        Thread.sleep(wait);
        CompletableFuture<Void> saved = new CompletableFuture<>();
        File dir = new File(System.getProperty("user.dir"), "smoke");
        onClient(() -> {
            RenderTarget target;
            try {
                target = (RenderTarget) Minecraft.class.getMethod("getMainRenderTarget").invoke(mc());
            } catch (NoSuchMethodException e) {
                target = (RenderTarget) mc().gameRenderer.getClass().getMethod("mainRenderTarget").invoke(mc().gameRenderer);
            }
            new File(dir, "screenshots").mkdirs();
            new File(dir, "screenshots/" + name + ".png").delete();
            for (Method m : Screenshot.class.getMethods()) {
                if (!m.getName().equals("grab") || m.getParameterCount() < 4 || m.getParameterTypes()[0] != File.class) continue;
                java.util.function.Consumer<Object> done = message -> saved.complete(null);
                if (m.getParameterCount() == 4) m.invoke(null, dir, name + ".png", target, done);
                else m.invoke(null, dir, name + ".png", target, 1, done);
            }
        });
        saved.get(60, TimeUnit.SECONDS);
        System.out.println("SMOKE screenshot " + name);
    }

    static Screen screen() {
        try {
            try {
                return (Screen) Minecraft.class.getField("screen").get(mc());
            } catch (NoSuchFieldException e) {
                return (Screen) mc().gui.getClass().getMethod("screen").invoke(mc().gui);
            }
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    static void setScreen(Screen screen) throws Exception {
        try {
            Minecraft.class.getMethod("setScreen", Screen.class).invoke(mc(), screen);
        } catch (NoSuchMethodException e) {
            mc().gui.getClass().getMethod("setScreen", Screen.class).invoke(mc().gui, screen);
        }
    }

}
