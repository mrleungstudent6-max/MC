package thetadev.constructionwand;

import net.minecraft.resources.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import thetadev.constructionwand.config.ConfigClient;
import thetadev.constructionwand.config.ConfigServer;
import thetadev.constructionwand.containers.ContainerManager;
import thetadev.constructionwand.containers.handlers.HandlerBundle;
import thetadev.constructionwand.containers.handlers.HandlerShulkerbox;
import thetadev.constructionwand.platform.Platform;
import thetadev.constructionwand.wand.undo.UndoHistory;

/** Loader independent core. Every loader entry point calls {@link #init(Platform)} once. */
public final class ConstructionWand
{
    public static final String MODID = "constructionwand";
    public static final Logger LOGGER = LogManager.getLogger("ConstructionWand");

    public static ConstructionWand instance;

    public final Platform platform;
    public final ContainerManager containerManager = new ContainerManager();
    public final UndoHistory undoHistory = new UndoHistory();

    private ConstructionWand(Platform platform) {
        this.platform = platform;
    }

    public static void init(Platform platform) {
        instance = new ConstructionWand(platform);
        ConfigServer.CONFIG.load(platform.configDir());
        if(platform.isClient()) ConfigClient.CONFIG.load(platform.configDir());

        // Vanilla containers first, so they behave the same on every loader
        instance.containerManager.register(new HandlerShulkerbox());
        instance.containerManager.register(new HandlerBundle());
        platform.registerContainers(instance.containerManager);

        LOGGER.info("ConstructionWand says hello - may the odds be ever in your favor.");
    }

    public static Identifier loc(String name) {
        return Identifier.fromNamespaceAndPath(MODID, name);
    }
}
