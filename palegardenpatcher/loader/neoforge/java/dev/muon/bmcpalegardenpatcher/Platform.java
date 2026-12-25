package dev.muon.bmcpalegardenpatcher;


final class Platform {
    /** Version of a mod, or null when it is not installed. */
    static String modVersion(String modId) {
        var file = net.neoforged.fml.loading.FMLLoader.getCurrent().getLoadingModList().getModFileById(modId);
        if (file == null) return null;
        return file.getMods().stream().filter(mod -> mod.getModId().equals(modId))
            .map(mod -> mod.getVersion().toString()).findFirst().orElse(null);
    }
}
