package thetadev.constructionwand.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
//#if MC < 12104
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import thetadev.constructionwand.client.LegacyItemModels;
//#endif
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.Item;
import thetadev.constructionwand.client.ClientHooks;
import thetadev.constructionwand.items.ModItems;
import thetadev.constructionwand.network.PacketServerConfig;
import thetadev.constructionwand.network.PacketUndoBlocks;

public class ConstructionWandFabricClient implements ClientModInitializer
{
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(PacketUndoBlocks.TYPE, (msg, context) -> ClientHooks.handle(msg));
        ClientPlayNetworking.registerGlobalReceiver(PacketServerConfig.TYPE, (msg, context) -> ClientHooks.handle(msg));
        //#if MC < 12104
        LegacyItemModels.registerProperties();
        ColorProviderRegistry.ITEM.register(LegacyItemModels::getColor, ModItems.wands().toArray(new Item[0]));
        //#endif
    }

    static void sendToServer(CustomPacketPayload payload) {
        // Server without the mod
        if(ClientPlayNetworking.canSend(payload.type())) ClientPlayNetworking.send(payload);
    }
}
