package thetadev.constructionwand.neoforge;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
//#if MC >= 12107
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
//#else
import net.neoforged.neoforge.network.PacketDistributor;
//#endif
//#if MC < 12104
import net.minecraft.world.item.Item;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import thetadev.constructionwand.client.LegacyItemModels;
import thetadev.constructionwand.items.ModItems;
//#endif
import thetadev.constructionwand.ConstructionWand;
import thetadev.constructionwand.client.ClientHooks;
import thetadev.constructionwand.client.ScreenConfig;
import thetadev.constructionwand.network.PacketServerConfig;
import thetadev.constructionwand.network.PacketUndoBlocks;

@Mod(value = ConstructionWand.MODID, dist = Dist.CLIENT)
public class ConstructionWandNeoForgeClient
{
    public ConstructionWandNeoForgeClient(IEventBus modBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new ScreenConfig(parent));
        //#if MC < 12104
        modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(LegacyItemModels::registerProperties));
        modBus.addListener((RegisterColorHandlersEvent.Item event) ->
                event.register(LegacyItemModels::getColor, ModItems.wands().toArray(new Item[0])));
        //#endif
    }

    // Separate methods, so that a dedicated server never has to load client classes

    static void handle(PacketUndoBlocks msg) {
        ClientHooks.handle(msg);
    }

    static void handle(PacketServerConfig msg) {
        ClientHooks.handle(msg);
    }

    static void sendToServer(CustomPacketPayload payload) {
        //#if MC >= 12107
        ClientPacketDistributor.sendToServer(payload);
        //#else
        PacketDistributor.sendToServer(payload);
        //#endif
    }
}
