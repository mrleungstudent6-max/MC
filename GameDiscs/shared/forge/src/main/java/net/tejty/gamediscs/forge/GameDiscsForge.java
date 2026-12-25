package net.tejty.gamediscs.forge;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.SimpleChannel;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import net.tejty.gamediscs.GameDiscsMod;
import net.tejty.gamediscs.forge.loot.ItemModifier;
import net.tejty.gamediscs.forge.loot.ItemTagModifier;
import net.tejty.gamediscs.networking.packet.SetBestScorePacket;
import net.tejty.gamediscs.util.Registrar;

@Mod(GameDiscsMod.MOD_ID)
public class GameDiscsForge {
    static final SimpleChannel CHANNEL = ChannelBuilder.named(GameDiscsMod.id("main")).networkProtocolVersion(1).simpleChannel()
            .play().serverbound()
            .addMain(SetBestScorePacket.class, SetBestScorePacket.STREAM_CODEC.<RegistryFriendlyByteBuf>cast(),
                    (packet, context) -> packet.handle(context.getSender()))
            .build();

    public GameDiscsForge(FMLJavaModLoadingContext context) {
        RegisterEvent.getBus(context.getModBusGroup()).addListener(GameDiscsForge::register);
        if (FMLEnvironment.dist == Dist.CLIENT) GameDiscsForgeClient.init();
    }

    private static void register(RegisterEvent event) {
        for (Registrar<?> registrar : GameDiscsMod.REGISTRARS) registerAll(event, registrar);
        event.register(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, helper -> {
            helper.register(GameDiscsMod.id("add_item"), ItemModifier.CODEC);
            helper.register(GameDiscsMod.id("add_item_tag"), ItemTagModifier.CODEC);
        });
    }

    private static <T> void registerAll(RegisterEvent event, Registrar<T> registrar) {
        event.register(registrar.key, helper -> registrar.register(helper::register));
    }
}
