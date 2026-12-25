package com.therandomlabs.randompatches.loader;

import java.nio.file.Path;
//#if fabric
import net.fabricmc.loader.api.FabricLoader;
//#elif neoforge
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
//#else
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLPaths;
//#endif

/** What the mod needs to know from the mod loader. Only {@link #configDir} works before the mods are loaded. */
public final class LoaderHooks {
	private LoaderHooks() {}

	public static Path configDir() {
		//#if fabric
		return FabricLoader.getInstance().getConfigDir();
		//#else
		return FMLPaths.CONFIGDIR.get();
		//#endif
	}

	/** Without the mods that are part of another one. */
	public static int modCount() {
		//#if fabric
		return (int) FabricLoader.getInstance().getAllMods().stream().filter(mod -> !mod.getContainingMod().isPresent()).count();
		//#else
		try {
			//#if forge && mc >= 260000
			return ModList.size();
			//#else
			return ModList.get().size();
			//#endif
		} catch (NullPointerException e) {
			return 0; // the first window title is made before the mod list
		}
		//#endif
	}

	/** Null if the mod is not installed. */
	public static String modVersion(String mod) {
		//#if fabric
		return FabricLoader.getInstance().getModContainer(mod).map(container -> container.getMetadata().getVersion().getFriendlyString()).orElse(null);
		//#else
		try {
			//#if forge && mc >= 260000
			return ModList.getModContainerById(mod).map(container -> container.getModInfo().getVersion().toString()).orElse(null);
			//#else
			return ModList.get().getModContainerById(mod).map(container -> container.getModInfo().getVersion().toString()).orElse(null);
			//#endif
		} catch (NullPointerException e) {
			return null; // see modCount
		}
		//#endif
	}
}
