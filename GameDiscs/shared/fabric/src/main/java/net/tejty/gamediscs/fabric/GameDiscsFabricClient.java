package net.tejty.gamediscs.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.tejty.gamediscs.client.ClientUtils;

public class GameDiscsFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientUtils.sendToServer = ClientPlayNetworking::send;
    }
}
