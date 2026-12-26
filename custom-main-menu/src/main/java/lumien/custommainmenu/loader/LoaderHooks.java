package lumien.custommainmenu.loader;

import java.nio.file.Path;
import net.minecraft.client.gui.screens.Screen;
//#if fabric
import com.terraformersmc.modmenu.ModMenu;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.loader.api.FabricLoader;
//#elif neoforge
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
//#if mc >= 260200
import net.neoforged.neoforge.client.gui.modlist.ModListScreen;
//#else
import net.neoforged.neoforge.client.gui.ModListScreen;
//#endif
//#else
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLPaths;
//#if mc >= 11900
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.gui.ModListScreen;
//#elif mc >= 11802
import net.minecraftforge.client.ConfigGuiHandler;
import net.minecraftforge.client.gui.ModListScreen;
//#else
import net.minecraftforge.fml.client.ConfigGuiHandler;
import net.minecraftforge.fml.client.gui.screen.ModListScreen;
import net.minecraftforge.fml.loading.moddiscovery.ModInfo;
//#endif
//#endif

/** What the mod needs to know from the mod loader. */
public final class LoaderHooks {
	private LoaderHooks() {}

	public static boolean isForgeLike() {
		//#if fabric
		return false;
		//#else
		return true;
		//#endif
	}

	//#if fabric
	public static Path configDir() {
		return FabricLoader.getInstance().getConfigDir();
	}

	public static String loaderName() {
		return isLoaded("quilt_loader") ? "Quilt" : "Fabric";
	}

	public static String loaderVersion() {
		String loader = isLoaded("quilt_loader") ? "quilt_loader" : "fabricloader";
		return FabricLoader.getInstance().getModContainer(loader).map(mod -> mod.getMetadata().getVersion().getFriendlyString()).orElse("");
	}

	public static int modCount() {
		return FabricLoader.getInstance().getAllMods().size();
	}

	private static boolean isLoaded(String mod) {
		return FabricLoader.getInstance().isModLoaded(mod);
	}

	/** Fabric has no mod list of its own, it comes from Mod Menu. */
	public static boolean hasModList() {
		return isLoaded("modmenu");
	}

	public static Screen modListScreen(Screen parent) {
		return ModMenuApi.createModsScreen(parent);
	}

	public static Screen modConfigScreen(String mod, Screen parent) {
		return hasModList() ? ModMenu.getConfigScreen(mod, parent) : null;
	}
	//#else
	public static Path configDir() {
		return FMLPaths.CONFIGDIR.get();
	}

	public static String loaderName() {
		//#if neoforge
		return "NeoForge";
		//#else
		return "Forge";
		//#endif
	}

	public static String loaderVersion() {
		//#if neoforge
		return version("neoforge");
		//#else
		return version("forge");
		//#endif
	}

	private static java.util.Optional<? extends ModContainer> container(String mod) {
		//#if forge && mc >= 260000
		return ModList.getModContainerById(mod);
		//#else
		return ModList.get().getModContainerById(mod);
		//#endif
	}

	private static String version(String mod) {
		return container(mod).map(container -> container.getModInfo().getVersion().toString()).orElse("");
	}

	public static int modCount() {
		//#if forge && mc >= 260000
		return ModList.size();
		//#else
		return ModList.get().size();
		//#endif
	}

	public static boolean hasModList() {
		return true;
	}

	public static Screen modListScreen(Screen parent) {
		//#if neoforge && mc >= 260200
		return ModListScreen.create(parent);
		//#else
		return new ModListScreen(parent);
		//#endif
	}

	public static Screen modConfigScreen(String mod, Screen parent) {
		//#if neoforge
		return container(mod)
				.flatMap(container -> IConfigScreenFactory.getForMod(container.getModInfo()).map(factory -> factory.createScreen(container, parent)))
				.orElse(null);
		//#elif mc >= 11900
		return container(mod).flatMap(container -> ConfigScreenHandler.getScreenFactoryFor(container.getModInfo()))
				.map(factory -> factory.apply(Minecraft.getInstance(), parent)).orElse(null);
		//#elif mc >= 11802
		return container(mod).flatMap(container -> ConfigGuiHandler.getGuiFactoryFor(container.getModInfo()))
				.map(factory -> factory.apply(Minecraft.getInstance(), parent)).orElse(null);
		//#else
		return container(mod).flatMap(container -> ConfigGuiHandler.getGuiFactoryFor((ModInfo) container.getModInfo()))
				.map(factory -> factory.apply(Minecraft.getInstance(), parent)).orElse(null);
		//#endif
	}
	//#endif
}
