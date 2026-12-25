package dev.muon.bmcpalegardenpatcher;

import net.fabricmc.loader.api.FabricLoader;

final class Platform {
    /** Version of a mod, or null when it is not installed. */
    static String modVersion(String modId) {
        return FabricLoader.getInstance().getModContainer(modId)
            .map(mod -> mod.getMetadata().getVersion().getFriendlyString()).orElse(null);
    }
}
