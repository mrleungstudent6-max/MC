package thetadev.constructionwand.forge;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
//#if MC < 12106
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
//#endif
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegisterEvent;
import thetadev.constructionwand.ConstructionWand;
import thetadev.constructionwand.basics.ModStats;
import thetadev.constructionwand.items.ModItems;
import thetadev.constructionwand.network.PacketServerConfig;

@Mod(ConstructionWand.MODID)
public class ConstructionWandForge
{
    public ConstructionWandForge(FMLJavaModLoadingContext context) {
        ConstructionWand.init(new ForgePlatform());
        ForgeNetwork.register();

        //#if MC >= 12106
        var modBus = context.getModBusGroup();
        RegisterEvent.getBus(modBus).addListener(ConstructionWandForge::register);
        FMLCommonSetupEvent.getBus(modBus).addListener(ConstructionWandForge::commonSetup);
        BuildCreativeModeTabContentsEvent.BUS.addListener(ConstructionWandForge::addCreative);
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(ConstructionWandForge::logIn);
        PlayerEvent.PlayerLoggedOutEvent.BUS.addListener(ConstructionWandForge::logOut);
        //#else
        IEventBus modBus = context.getModEventBus();
        modBus.addListener(ConstructionWandForge::register);
        modBus.addListener(ConstructionWandForge::commonSetup);
        modBus.addListener(ConstructionWandForge::addCreative);
        MinecraftForge.EVENT_BUS.addListener(ConstructionWandForge::logIn);
        MinecraftForge.EVENT_BUS.addListener(ConstructionWandForge::logOut);
        //#endif

        if(ConstructionWand.instance.platform.isClient()) ConstructionWandForgeClient.init(context);
        //#if SELFTEST
        thetadev.constructionwand.selftest.SelfTest.install();
        //#endif
    }

    private static void register(RegisterEvent event) {
        event.register(Registries.ITEM, helper -> ModItems.registerItems(helper::register));
        event.register(Registries.RECIPE_SERIALIZER, helper -> ModItems.registerRecipeSerializers(helper::register));
        event.register(Registries.CUSTOM_STAT, helper -> ModStats.register(helper::register));
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModStats::init);
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if(event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) ModItems.wands().forEach(item -> event.accept(() -> item));
        else if(event.getTabKey() == CreativeModeTabs.INGREDIENTS) ModItems.cores().forEach(item -> event.accept(() -> item));
    }

    private static void logIn(PlayerEvent.PlayerLoggedInEvent event) {
        if(event.getEntity() instanceof ServerPlayer player)
            ConstructionWand.instance.platform.sendToPlayer(player, PacketServerConfig.current());
    }

    private static void logOut(PlayerEvent.PlayerLoggedOutEvent event) {
        ConstructionWand.instance.undoHistory.removePlayer(event.getEntity());
    }
}
