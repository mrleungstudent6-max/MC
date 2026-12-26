package thetadev.constructionwand.selftest;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import thetadev.constructionwand.ConstructionWand;
import thetadev.constructionwand.api.IWandUpgrade;
import thetadev.constructionwand.basics.option.WandOptions;
import thetadev.constructionwand.client.ClientHooks;
import thetadev.constructionwand.client.RenderBlockPreview;
import thetadev.constructionwand.client.ScreenConfig;
import thetadev.constructionwand.client.ScreenWand;
import thetadev.constructionwand.config.ConfigServer;
import thetadev.constructionwand.items.ModItems;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Scripted client session. Started from a thread that only posts tasks to the client/server threads.
 * Writes the name of the wanted screenshot to shot.txt and waits until the test script deleted it.
 */
public final class SelfTestClient
{
    private static final StringBuilder REPORT = new StringBuilder();
    private static int failed;

    private SelfTestClient() {
    }

    static void install() {
        Thread thread = new Thread(SelfTestClient::run, "wand-client-test");
        thread.setDaemon(true);
        thread.start();
    }

    private interface Check
    {
        boolean get() throws Exception;
    }

    private static void check(String name, Check check) {
        boolean ok;
        String extra = "";
        try {
            ok = onClient(check);
        } catch(Throwable t) {
            ok = false;
            extra = " " + t;
            ConstructionWand.LOGGER.error("Client test failed: {}", name, t);
        }
        if(!ok) failed++;
        REPORT.append(ok ? "PASS " : "FAIL ").append(name).append(extra).append('\n');
    }

    private static boolean onClient(Check check) throws Exception {
        return Minecraft.getInstance().submit(() -> {
            try {
                return check.get();
            } catch(Exception e) {
                throw new RuntimeException(e);
            }
        }).get();
    }

    private static void waitFor(String what, Check check, int seconds) throws Exception {
        for(int i = 0; i < seconds * 4; i++) {
            Thread.sleep(250);
            if(Minecraft.getInstance() != null && onClient(check)) return;
        }
        throw new IllegalStateException("Timeout: " + what);
    }

    private static void shot(String name) throws Exception {
        Thread.sleep(1200);
        request("shot.txt", name);
    }

    /** Real keyboard and mouse input, sent by xdotool */
    private static void input(String command) throws Exception {
        request("input.txt", command);
        Thread.sleep(1000);
    }

    private static void request(String fileName, String content) throws Exception {
        Path file = Path.of(fileName);
        Path tmp = Path.of("request.tmp");
        Files.writeString(tmp, content);
        Files.move(tmp, file);
        for(int i = 0; i < 600 && Files.exists(file); i++) Thread.sleep(100);
    }

    private static Button button(String text) {
        Screen screen = ClientHooks.currentScreen();
        for(GuiEventListener child : screen.children()) {
            if(child instanceof Button b && b.getMessage().getString().startsWith(text)) return b;
        }
        throw new IllegalStateException("No button " + text);
    }

    private static void press(Button button) {
        if(!button.active) throw new IllegalStateException("Inactive button");
        //#if MC >= 260400
        button.onPress(new net.minecraft.client.input.KeyEvent(257, 0, 0, false));
        //#elseif MC >= 12109
        button.onPress(new net.minecraft.client.input.KeyEvent(257, 0, 0));
        //#else
        button.onPress();
        //#endif
    }

    private static String tr(String key) {
        return net.minecraft.network.chat.Component.translatable("constructionwand.config." + key).getString();
    }

    private static void onServer(java.util.function.BiConsumer<ServerLevel, ServerPlayer> action) throws Exception {
        IntegratedServer server = Minecraft.getInstance().getSingleplayerServer();
        server.submit(() -> {
            ServerPlayer player = server.getPlayerList().getPlayers().get(0);
            action.accept((ServerLevel) player.level(), player);
        }).get();
    }

    private static void run() {
        try {
            script();
        } catch(Throwable t) {
            failed++;
            REPORT.append("FAIL script: ").append(t).append('\n');
            ConstructionWand.LOGGER.error("Client test failed", t);
        }
        REPORT.append("RESULT failed=").append(failed).append('\n');
        ConstructionWand.LOGGER.info("Client test\n{}", REPORT);
        try {
            Files.writeString(Path.of("clienttest-result.txt"), REPORT);
        } catch(java.io.IOException e) {
            ConstructionWand.LOGGER.error("Could not write result", e);
        }
        Minecraft.getInstance().execute(() -> Minecraft.getInstance().stop());
    }

    private static void script() throws Exception {
        waitFor("player", () -> Minecraft.getInstance().player != null && ClientHooks.currentScreen() == null, 400);
        Minecraft mc = Minecraft.getInstance();
        if(!mc.hasSingleplayerServer()) {
            multiplayerScript();
            return;
        }
        onServer((world, player) -> {
            player.setGameMode(GameType.SURVIVAL);
            //#if MC < 12109
            world.setDayTime(6000);
            //#endif
            BlockPos p = new BlockPos(100, 120, 100);
            for(BlockPos pos : BlockPos.betweenClosed(p.offset(-9, 0, -9), p.offset(9, 0, 9))) world.setBlock(pos, Blocks.SMOOTH_QUARTZ.defaultBlockState(), 3);
            for(BlockPos pos : BlockPos.betweenClosed(p.offset(-2, 1, 5), p.offset(2, 3, 5))) world.setBlock(pos, Blocks.STONE_BRICKS.defaultBlockState(), 3);
            player.getInventory().clearContent();
            ItemStack plain = new ItemStack(ModItems.WAND_IRON);
            ItemStack angel = new ItemStack(ModItems.WAND_DIAMOND);
            new WandOptions(angel).addUpgrade((IWandUpgrade) ModItems.CORE_ANGEL);
            new WandOptions(angel).cores.setValueString("constructionwand:core_angel");
            ItemStack destruction = new ItemStack(ModItems.WAND_INFINITY);
            new WandOptions(destruction).addUpgrade((IWandUpgrade) ModItems.CORE_ANGEL);
            new WandOptions(destruction).addUpgrade((IWandUpgrade) ModItems.CORE_DESTRUCTION);
            new WandOptions(destruction).cores.setValueString("constructionwand:core_destruction");
            ItemStack[] stacks = {plain, new ItemStack(ModItems.WAND_STONE), angel, destruction,
                    new ItemStack(ModItems.CORE_ANGEL), new ItemStack(ModItems.CORE_DESTRUCTION), new ItemStack(Items.STONE_BRICKS, 64)};
            for(int i = 0; i < stacks.length; i++) player.getInventory().setItem(i, stacks[i]);
            player.connection.teleport(100.5, 121, 101.5, 0, 0);
        });
        // Chunks take a while to arrive on a busy machine
        waitFor("wall", () -> mc.level.getBlockState(new BlockPos(100, 122, 105)).is(Blocks.STONE_BRICKS) && mc.player.onGround()
                && mc.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit && hit.getBlockPos().getZ() == 105, 60);
        Thread.sleep(1000);

        check("preview shows 15 blocks", () -> {
            RenderBlockPreview.Preview preview = RenderBlockPreview.get();
            return preview != null && preview.blocks().size() == 15 && preview.color() == RenderBlockPreview.COLOR_PLACE;
        });
        shot("1-preview");

        // Real right click through client, network and server
        check("right click", () -> {
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, (net.minecraft.world.phys.BlockHitResult) mc.hitResult);
            return true;
        });
        Thread.sleep(1500);
        check("blocks placed on client", () -> mc.level.getBlockState(new BlockPos(100, 122, 104)).is(Blocks.STONE_BRICKS)
                && mc.level.getBlockState(new BlockPos(98, 121, 104)).is(Blocks.STONE_BRICKS));

        // Undo packet round trip
        check("query undo", () -> {
            RenderBlockPreview.undoBlocks = null;
            ConstructionWand.instance.platform.sendToServer(new thetadev.constructionwand.network.PacketQueryUndo(true));
            return true;
        });
        Thread.sleep(1000);
        check("undo blocks received", () -> RenderBlockPreview.undoBlocks != null && RenderBlockPreview.undoBlocks.size() == 15);

        check("open wand screen", () -> {
            ClientHooks.setScreen(new ScreenWand(mc.player.getMainHandItem()));
            return ClientHooks.currentScreen() instanceof ScreenWand;
        });
        shot("2-wand-screen");
        String lock = net.minecraft.network.chat.Component.translatable("constructionwand.option.lock").getString();
        check("change option", () -> {
            press(button(lock));
            return true;
        });
        Thread.sleep(1000);
        WandOptions.LOCK expected = new WandOptions(mc.player.getMainHandItem()).lock.get();
        WandOptions.LOCK[] actual = new WandOptions.LOCK[1];
        onServer((world, player) -> actual[0] = new WandOptions(player.getMainHandItem()).lock.get());
        check("option arrived on server", () -> actual[0] == expected && expected != WandOptions.LOCK.NOLOCK);

        // Config screen: turn the angel core off
        check("open config from wand screen", () -> {
            press(button(tr("open")));
            return ClientHooks.currentScreen() instanceof ScreenConfig;
        });
        shot("3-config-client");
        check("feature page", () -> {
            press(button(">"));
            return button(tr("features.AngelCore")).active;
        });
        check("toggle", () -> {
            Button b = button(tr("features.AngelCore"));
            String before = b.getMessage().getString();
            press(b);
            return !before.equals(b.getMessage().getString()) && ConfigServer.ENABLE_ANGEL.get();
        });
        shot("4-config-features");
        check("all pages open", () -> {
            for(int i = 0; i < 20; i++) press(button(">"));
            return true;
        });
        check("general page", () -> {
            for(int i = 0; i < 40; i++) {
                for(GuiEventListener child : ClientHooks.currentScreen().children()) {
                    if(child instanceof AbstractWidget w && w.getMessage().getString().equals(tr("misc.UndoHistory"))) return true;
                }
                press(button(">"));
            }
            return false;
        });
        shot("5-config-general");
        check("save", () -> {
            press(button(net.minecraft.network.chat.CommonComponents.GUI_DONE.getString()));
            return ClientHooks.currentScreen() instanceof ScreenWand && !ConfigServer.ENABLE_ANGEL.get();
        });
        check("saved to file", () -> com.google.gson.JsonParser.parseString(Files.readString(ConstructionWand.instance.platform.configDir().resolve("constructionwand-server.json")))
                .getAsJsonObject().getAsJsonObject("features").get("AngelCore").getAsString().equals("false"));
        check("restore", () -> {
            ConfigServer.ENABLE_ANGEL.set(true);
            ConfigServer.CONFIG.save();
            ClientHooks.setScreen(null);
            return true;
        });
        //#if FABRIC
        if(net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("modmenu"))
        //#endif
        {
            check("config screen from mod list", () -> {
                ClientHooks.setScreen(modListScreen(mc));
                return ClientHooks.currentScreen() instanceof ScreenConfig;
            });
            check("cancel", () -> {
                press(button(net.minecraft.network.chat.CommonComponents.GUI_CANCEL.getString()));
                return !(ClientHooks.currentScreen() instanceof ScreenConfig);
            });
            check("close", () -> {
                ClientHooks.setScreen(null);
                return true;
            });
        }
        shot("6-hotbar");
        inputScript(mc);
    }

    /** Asks the loader (or Mod Menu) for the screen that its config button opens */
    private static Screen modListScreen(Minecraft mc) {
        //#if FABRIC
        return net.fabricmc.loader.api.FabricLoader.getInstance().getEntrypointContainers("modmenu", com.terraformersmc.modmenu.api.ModMenuApi.class).stream()
                .filter(e -> e.getProvider().getMetadata().getId().equals("constructionwand"))
                .findFirst().orElseThrow().getEntrypoint().getModConfigScreenFactory().create(null);
        //#elseif NEOFORGE
        var container = net.neoforged.fml.ModList.get().getModContainerById("constructionwand").orElseThrow();
        return net.neoforged.neoforge.client.gui.IConfigScreenFactory.getForMod(container.getModInfo()).orElseThrow().createScreen(container, null);
        //#else
        //#if MC >= 260100
        var info = net.minecraftforge.fml.ModList.getModContainerById("constructionwand").orElseThrow().getModInfo();
        //#else
        var info = net.minecraftforge.fml.ModList.get().getModContainerById("constructionwand").orElseThrow().getModInfo();
        //#endif
        return net.minecraftforge.client.ConfigScreenHandler.getScreenFactoryFor(info).orElseThrow().apply(mc, null);
        //#endif
    }

    private static void inputScript(Minecraft mc) throws Exception {
        input("mousemove 640 360 keydown Shift_L");
        check("sneaking", () -> mc.player.isCrouching());
        WandOptions.LOCK before = new WandOptions(mc.player.getMainHandItem()).lock.get();
        input("click 4");
        check("sneak + scroll changes restriction", () -> new WandOptions(mc.player.getMainHandItem()).lock.get() != before);
        check("scrolling did not change the slot", () -> mc.player.getMainHandItem().is(ModItems.WAND_IRON));

        check("clear undo preview", () -> {
            RenderBlockPreview.undoBlocks = null;
            return true;
        });
        input("keydown Control_L");
        check("sneak + ctrl shows undo preview", () -> {
            RenderBlockPreview.Preview preview = RenderBlockPreview.get();
            return preview != null && preview.color() == RenderBlockPreview.COLOR_UNDO && preview.blocks().size() == 15;
        });
        shot("7-undo-preview");
        input("click 3");
        check("sneak + ctrl + right click undoes", () -> mc.level.getBlockState(new BlockPos(100, 122, 104)).isAir()
                && mc.level.getBlockState(new BlockPos(100, 122, 105)).is(Blocks.STONE_BRICKS));

        onServer((world, player) -> {
            player.getInventory().setItem(0, player.getInventory().getItem(3));
            player.connection.teleport(100.5, 121, 101.5, 0, -80);
        });
        Thread.sleep(1000);
        input("click 3");
        check("sneak + ctrl + right click in air opens the screen", () -> ClientHooks.currentScreen() instanceof ScreenWand);
        input("keyup Control_L keyup Shift_L key Escape");
        check("escape closes the screen", () -> ClientHooks.currentScreen() == null);
        input("keydown Shift_L");
        check("infinity wand has the destruction core", () ->
                new WandOptions(mc.player.getMainHandItem()).cores.getValueString().equals("constructionwand:core_destruction"));
        input("click 1");
        check("sneak + left click in air changes core", () ->
                !new WandOptions(mc.player.getMainHandItem()).cores.getValueString().equals("constructionwand:core_destruction"));
        input("keyup Shift_L");
    }

    /** Expects a server with a disabled angel core that puts a wand with a renamed option into the first slot */
    private static void multiplayerScript() throws Exception {
        Minecraft mc = Minecraft.getInstance();
        waitFor("wand", () -> mc.player.getMainHandItem().is(ModItems.WAND_IRON), 60);
        check("server config received", () -> ConfigServer.CONFIG.isRemote() && !ConfigServer.ENABLE_ANGEL.get() && ConfigServer.ENABLE_UNDO.get());
        check("server settings are read only", () -> {
            ClientHooks.setScreen(new ScreenConfig(null));
            press(button(">"));
            return !button(tr("features.AngelCore")).active && !button(net.minecraft.network.chat.Component.translatable("controls.reset").getString()).active;
        });
        shot("7-config-multiplayer");
        check("query undo", () -> {
            ClientHooks.setScreen(null);
            RenderBlockPreview.undoBlocks = null;
            ConstructionWand.instance.platform.sendToServer(new thetadev.constructionwand.network.PacketQueryUndo(true));
            return true;
        });
        Thread.sleep(1500);
        check("undo answer received", () -> RenderBlockPreview.undoBlocks != null && RenderBlockPreview.undoBlocks.isEmpty());
        check("change option", () -> {
            ConstructionWand.instance.platform.sendToServer(new thetadev.constructionwand.network.PacketWandOption("lock", "vertical", false));
            return true;
        });
        Thread.sleep(1500);
        // The client did not change its own stack, so this comes from the server
        check("option set by server", () -> new WandOptions(mc.player.getMainHandItem()).lock.get() == WandOptions.LOCK.VERTICAL);
        check("disconnect", () -> {
            mc.getConnection().getConnection().disconnect(net.minecraft.network.chat.Component.literal("done"));
            return true;
        });
        Thread.sleep(3000);
        check("local config restored", () -> !ConfigServer.CONFIG.isRemote() && ConfigServer.ENABLE_ANGEL.get());
    }
}
