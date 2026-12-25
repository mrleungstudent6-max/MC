package dev.kosmx.playerAnim.smoke;

public class SmokeFabric implements net.fabricmc.api.ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SmokeTest.start();
    }
}
