package thetadev.constructionwand.neoforge;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.RegisterEvent;
import thetadev.constructionwand.ConstructionWand;
import thetadev.constructionwand.basics.ModStats;
import thetadev.constructionwand.items.ModItems;
import thetadev.constructionwand.network.PacketQueryUndo;
import thetadev.constructionwand.network.PacketServerConfig;
import thetadev.constructionwand.network.PacketUndoBlocks;
import thetadev.constructionwand.network.PacketWandOption;

@Mod(ConstructionWand.MODID)
public class ConstructionWandNeoForge
{
    public ConstructionWandNeoForge(IEventBus modBus) {
        ConstructionWand.init(new NeoForgePlatform());

        modBus.addListener(ConstructionWandNeoForge::register);
        modBus.addListener(ConstructionWandNeoForge::registerPayloads);
        modBus.addListener(ConstructionWandNeoForge::addCreative);
        modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(ModStats::init));

        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
            if(event.getEntity() instanceof ServerPlayer player)
                ConstructionWand.instance.platform.sendToPlayer(player, PacketServerConfig.current());
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) ->
                ConstructionWand.instance.undoHistory.removePlayer(event.getEntity()));
        //#if SELFTEST
        thetadev.constructionwand.selftest.SelfTest.install();
        //#endif
    }

    private static void register(RegisterEvent event) {
        event.register(Registries.ITEM, helper -> ModItems.registerItems(helper::register));
        event.register(Registries.RECIPE_SERIALIZER, helper -> ModItems.registerRecipeSerializers(helper::register));
        event.register(Registries.CUSTOM_STAT, helper -> ModStats.register(helper::register));
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(PacketQueryUndo.TYPE, PacketQueryUndo.CODEC, (msg, ctx) -> msg.handle((ServerPlayer) ctx.player()));
        registrar.playToServer(PacketWandOption.TYPE, PacketWandOption.CODEC, (msg, ctx) -> msg.handle((ServerPlayer) ctx.player()));
        registrar.playToClient(PacketUndoBlocks.TYPE, PacketUndoBlocks.CODEC, (msg, ctx) -> ConstructionWandNeoForgeClient.handle(msg));
        registrar.playToClient(PacketServerConfig.TYPE, PacketServerConfig.CODEC, (msg, ctx) -> ConstructionWandNeoForgeClient.handle(msg));
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if(event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) ModItems.wands().forEach(event::accept);
        else if(event.getTabKey() == CreativeModeTabs.INGREDIENTS) ModItems.cores().forEach(event::accept);
    }
}
