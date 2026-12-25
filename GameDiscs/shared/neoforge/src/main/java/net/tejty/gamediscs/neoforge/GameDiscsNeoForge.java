package net.tejty.gamediscs.neoforge;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.tejty.gamediscs.GameDiscsMod;
import net.tejty.gamediscs.neoforge.loot.ItemModifier;
import net.tejty.gamediscs.neoforge.loot.ItemTagModifier;
import net.tejty.gamediscs.networking.packet.SetBestScorePacket;
import net.tejty.gamediscs.util.Registrar;

@Mod(GameDiscsMod.MOD_ID)
public class GameDiscsNeoForge {
    public GameDiscsNeoForge(IEventBus eventBus, Dist dist) {
        eventBus.addListener(GameDiscsNeoForge::register);
        eventBus.addListener(GameDiscsNeoForge::registerPayloads);
        if (dist.isClient()) GameDiscsNeoForgeClient.init();
    }

    private static void register(RegisterEvent event) {
        for (Registrar<?> registrar : GameDiscsMod.REGISTRARS) registerAll(event, registrar);
        event.register(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, helper -> {
            helper.register(GameDiscsMod.id("add_item"), ItemModifier.CODEC);
            helper.register(GameDiscsMod.id("add_item_tag"), ItemTagModifier.CODEC);
        });
    }

    private static <T> void registerAll(RegisterEvent event, Registrar<T> registrar) {
        event.register(registrar.key, helper -> registrar.register(helper::register));
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar(GameDiscsMod.MOD_ID).versioned("GD.1").playToServer(SetBestScorePacket.TYPE, SetBestScorePacket.STREAM_CODEC,
                (packet, context) -> context.enqueueWork(() -> packet.handle((ServerPlayer) context.player())));
    }
}
