package net.tejty.gamediscs.forge;

import net.minecraftforge.network.PacketDistributor;
import net.tejty.gamediscs.client.ClientUtils;

/** Separate class, it must not be loaded on a dedicated server */
class GameDiscsForgeClient {
    static void init() {
        ClientUtils.sendToServer = packet -> GameDiscsForge.CHANNEL.send(packet, PacketDistributor.SERVER.noArg());
    }
}
