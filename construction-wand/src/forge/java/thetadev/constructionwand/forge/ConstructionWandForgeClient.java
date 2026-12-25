package thetadev.constructionwand.forge;

//#if MC < 12104
import net.minecraft.world.item.Item;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import thetadev.constructionwand.client.LegacyItemModels;
import thetadev.constructionwand.items.ModItems;
//#endif
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import thetadev.constructionwand.client.ClientHooks;
import thetadev.constructionwand.client.ScreenConfig;
import thetadev.constructionwand.network.PacketServerConfig;
import thetadev.constructionwand.network.PacketUndoBlocks;

/** Only loaded on the client */
final class ConstructionWandForgeClient
{
    private ConstructionWandForgeClient() {
    }

    static void init(FMLJavaModLoadingContext context) {
        context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new ScreenConfig(parent)));
        //#if MC < 12104
        context.getModEventBus().addListener((FMLClientSetupEvent event) -> event.enqueueWork(LegacyItemModels::registerProperties));
        context.getModEventBus().addListener((RegisterColorHandlersEvent.Item event) ->
                event.register(LegacyItemModels::getColor, ModItems.wands().toArray(new Item[0])));
        //#endif
    }

    static void handle(PacketUndoBlocks msg) {
        ClientHooks.handle(msg);
    }

    static void handle(PacketServerConfig msg) {
        ClientHooks.handle(msg);
    }
}
