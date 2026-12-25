package dev.muon.bmcpalegardenpatcher;

import net.minecraftforge.fml.loading.LoadingModList;

final class Platform {
    /** Version of a mod, or null when it is not installed. */
    static String modVersion(String modId) {
        var file = LoadingModList.get().getModFileById(modId);
        if (file == null) return null;
        return file.getMods().stream().filter(mod -> mod.getModId().equals(modId))
            .map(mod -> mod.getVersion().toString()).findFirst().orElse(null);
    }
}
