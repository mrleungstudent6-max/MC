package thetadev.constructionwand.fabric;

import net.fabricmc.api.ModInitializer;
//#if MC >= 260100
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
//#else
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
//#endif
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;
import thetadev.constructionwand.ConstructionWand;
import thetadev.constructionwand.basics.ModStats;
import thetadev.constructionwand.items.ModItems;
import thetadev.constructionwand.network.PacketQueryUndo;
import thetadev.constructionwand.network.PacketServerConfig;
import thetadev.constructionwand.network.PacketUndoBlocks;
import thetadev.constructionwand.network.PacketWandOption;

public class ConstructionWandFabric implements ModInitializer
{
    @Override
    public void onInitialize() {
        ConstructionWand.init(new FabricPlatform());

        ModItems.registerItems((id, item) -> Registry.register(BuiltInRegistries.ITEM, id, item));
        ModItems.registerRecipeSerializers((id, serializer) -> Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, id, serializer));
        ModStats.register((id, stat) -> Registry.register(BuiltInRegistries.CUSTOM_STAT, id, stat));
        ModStats.init();

        //#if MC >= 260100
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(tab -> ModItems.wands().forEach(tab::accept));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(tab -> ModItems.cores().forEach(tab::accept));

        PayloadTypeRegistry.serverboundPlay().register(PacketQueryUndo.TYPE, PacketQueryUndo.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(PacketWandOption.TYPE, PacketWandOption.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(PacketUndoBlocks.TYPE, PacketUndoBlocks.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(PacketServerConfig.TYPE, PacketServerConfig.CODEC);
        //#else
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(tab -> ModItems.wands().forEach(tab::accept));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(tab -> ModItems.cores().forEach(tab::accept));

        PayloadTypeRegistry.playC2S().register(PacketQueryUndo.TYPE, PacketQueryUndo.CODEC);
        PayloadTypeRegistry.playC2S().register(PacketWandOption.TYPE, PacketWandOption.CODEC);
        PayloadTypeRegistry.playS2C().register(PacketUndoBlocks.TYPE, PacketUndoBlocks.CODEC);
        PayloadTypeRegistry.playS2C().register(PacketServerConfig.TYPE, PacketServerConfig.CODEC);
        //#endif
        ServerPlayNetworking.registerGlobalReceiver(PacketQueryUndo.TYPE, (msg, context) -> msg.handle(context.player()));
        ServerPlayNetworking.registerGlobalReceiver(PacketWandOption.TYPE, (msg, context) -> msg.handle(context.player()));

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                ConstructionWand.instance.platform.sendToPlayer(handler.player, PacketServerConfig.current()));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                ConstructionWand.instance.undoHistory.removePlayer(handler.player));
        //#if SELFTEST
        thetadev.constructionwand.selftest.SelfTest.install();
        //#endif
    }
}
