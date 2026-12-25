package net.tejty.gamediscs.smoke;

public class SmokeFabric implements net.fabricmc.api.ClientModInitializer {
    @Override
    public void onInitializeClient() {
        if (System.getenv("GAMEDISCS_VIDEO") == null) {
            SmokeTest.start();
            return;
        }
        try { // Only there with -Pvideo
            Class.forName("net.tejty.gamediscs.smoke.VideoShoot").getMethod("start").invoke(null);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }
}
