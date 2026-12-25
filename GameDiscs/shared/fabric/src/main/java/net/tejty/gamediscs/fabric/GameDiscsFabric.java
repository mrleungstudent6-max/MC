package net.tejty.gamediscs.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.tejty.gamediscs.GameDiscsMod;
import net.tejty.gamediscs.networking.packet.SetBestScorePacket;
import net.tejty.gamediscs.util.Registrar;

public class GameDiscsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        GameDiscsMod.REGISTRARS.forEach(GameDiscsFabric::register);
        PayloadTypeRegistry.serverboundPlay().register(SetBestScorePacket.TYPE, SetBestScorePacket.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(SetBestScorePacket.TYPE, (packet, context) -> packet.handle(context.player()));
        DiscLootTables.register();
    }

    @SuppressWarnings("unchecked")
    private static <T> void register(Registrar<T> registrar) {
        Registry<T> registry = (Registry<T>) BuiltInRegistries.REGISTRY.getValue(registrar.key.identifier());
        registrar.register((id, value) -> Registry.register(registry, id, value));
    }
}
