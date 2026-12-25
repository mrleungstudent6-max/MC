package thetadev.constructionwand.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import thetadev.constructionwand.ConstructionWand;
import thetadev.constructionwand.basics.WandUtil;
import thetadev.constructionwand.basics.option.WandOptions;
import thetadev.constructionwand.config.ConfigClient;
import thetadev.constructionwand.config.ConfigServer;
import thetadev.constructionwand.items.wand.ItemWand;
import thetadev.constructionwand.network.PacketQueryUndo;
import thetadev.constructionwand.network.PacketServerConfig;
import thetadev.constructionwand.network.PacketUndoBlocks;
import thetadev.constructionwand.network.PacketWandOption;

/** Client side input handling. Called by the mixins, only ever load this class on the client. */
public final class ClientHooks
{
    private static boolean optPressed;

    private ClientHooks() {
    }

    // --- Version differences ---

    public static Screen currentScreen() {
        //#if MC >= 260200
        return Minecraft.getInstance().gui.screen();
        //#else
        return Minecraft.getInstance().screen;
        //#endif
    }

    public static void setScreen(Screen screen) {
        //#if MC >= 260200
        Minecraft.getInstance().gui.setScreen(screen);
        //#else
        Minecraft.getInstance().setScreen(screen);
        //#endif
    }

    public static boolean hasShiftDown() {
        //#if MC >= 12109
        return Minecraft.getInstance().hasShiftDown();
        //#else
        return Screen.hasShiftDown();
        //#endif
    }

    private static InputConstants.Key optKey() {
        try {
            return InputConstants.getKey(ConfigClient.OPT_KEY.get());
        } catch(IllegalArgumentException e) {
            ConstructionWand.LOGGER.warn("Unknown key {}, using default", ConfigClient.OPT_KEY.get());
            ConfigClient.OPT_KEY.set(ConfigClient.OPT_KEY.def);
            return InputConstants.getKey(ConfigClient.OPT_KEY.def);
        }
    }

    public static Component optKeyName() {
        return optKey().getDisplayName();
    }

    public static boolean isOptKeyDown() {
        int key = optKey().getValue();
        //#if MC >= 260300
        return key > 0 && InputConstants.isKeyDown(key);
        //#elseif MC >= 12109
        return key > 0 && InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), key);
        //#else
        return key > 0 && InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), key);
        //#endif
    }

    // --- Key combinations ---

    public static boolean modeKeyCombDown(Player player) {
        return player.isCrouching() && (isOptKeyDown() || !ConfigClient.SHIFTOPT_MODE.get());
    }

    public static boolean guiKeyCombDown(Player player) {
        return player.isCrouching() && (isOptKeyDown() || !ConfigClient.SHIFTOPT_GUI.get());
    }

    // --- Events ---

    public static void onTick() {
        Minecraft mc = Minecraft.getInstance();
        if(mc.getConnection() == null) {
            optPressed = false;
            RenderBlockPreview.reset();
            if(ConfigServer.CONFIG.isRemote()) ConfigServer.CONFIG.clearRemote();
            return;
        }
        if(mc.player == null) return;

        // Send state of OPT key to server
        boolean optState = currentScreen() == null && WandUtil.holdingWand(mc.player) != null && isOptKeyDown();
        if(optPressed != optState) {
            optPressed = optState;
            ConstructionWand.instance.platform.sendToServer(new PacketQueryUndo(optState));
        }
    }

    /** Sneak+(OPT)+Scroll to change direction lock. Returns true if the scroll event was used. */
    public static boolean onScroll(double scroll) {
        Player player = Minecraft.getInstance().player;
        if(player == null || currentScreen() != null || scroll == 0) return false;

        ItemStack wand = WandUtil.holdingWand(player);
        if(wand == null || !modeKeyCombDown(player)) return false;

        WandOptions wandOptions = new WandOptions(wand);
        wandOptions.lock.next(scroll < 0);
        ConstructionWand.instance.platform.sendToServer(PacketWandOption.of(wandOptions.lock, true));
        return true;
    }

    /** Sneak+(OPT)+Left click empty space to change core */
    public static void onLeftClick() {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if(player == null || mc.hitResult == null || mc.hitResult.getType() != HitResult.Type.MISS) return;

        ItemStack wand = player.getItemInHand(InteractionHand.MAIN_HAND);
        if(!(wand.getItem() instanceof ItemWand) || !modeKeyCombDown(player)) return;

        WandOptions wandOptions = new WandOptions(wand);
        if(!wandOptions.cores.isEnabled()) return;
        wandOptions.cores.next();
        ConstructionWand.instance.platform.sendToServer(PacketWandOption.of(wandOptions.cores, true));
    }

    /** Sneak+(OPT)+Right click empty space to open the option screen */
    public static void tryOpenWandScreen(Player player, ItemStack wand) {
        if(player == Minecraft.getInstance().player && guiKeyCombDown(player)) setScreen(new ScreenWand(wand));
    }

    // --- Packets, called on the main thread ---

    public static void handle(PacketUndoBlocks packet) {
        RenderBlockPreview.undoBlocks = packet.undoBlocks();
    }

    public static void handle(PacketServerConfig packet) {
        // The integrated server shares its config with this client
        if(!Minecraft.getInstance().hasSingleplayerServer()) ConfigServer.CONFIG.applyRemote(packet.json());
    }

    /** Gameplay settings may only be edited while they are not controlled by a remote server */
    public static boolean canEditServerConfig() {
        Minecraft mc = Minecraft.getInstance();
        return mc.getConnection() == null || mc.hasSingleplayerServer();
    }

    /** Tells LAN guests about changed settings */
    public static void onServerConfigChanged() {
        IntegratedServer server = Minecraft.getInstance().getSingleplayerServer();
        if(server == null) return;
        server.execute(() -> {
            for(ServerPlayer player : server.getPlayerList().getPlayers()) {
                ConstructionWand.instance.platform.sendToPlayer(player, PacketServerConfig.current());
            }
        });
    }
}
