package net.tejty.gamediscs.neoforge;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.tejty.gamediscs.client.ClientUtils;

/** Separate class, it must not be loaded on a dedicated server */
class GameDiscsNeoForgeClient {
    static void init() {
        ClientUtils.sendToServer = ClientPacketDistributor::sendToServer;
    }
}
