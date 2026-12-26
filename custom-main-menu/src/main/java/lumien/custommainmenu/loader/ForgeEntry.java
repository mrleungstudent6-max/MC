//#if !fabric
package lumien.custommainmenu.loader;

import lumien.custommainmenu.CustomMainMenu;
import lumien.custommainmenu.gui.ConfigScreen;
//#if neoforge
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
//#else
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
//#if mc >= 260400
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
//#endif
//#if mc >= 11900
import net.minecraftforge.client.ConfigScreenHandler;
//#elif mc >= 11802
import net.minecraftforge.client.ConfigGuiHandler;
import net.minecraftforge.fml.IExtensionPoint;
//#else
import net.minecraftforge.fml.ExtensionPoint;
import net.minecraftforge.fml.network.FMLNetworkConstants;
import org.apache.commons.lang3.tuple.Pair;
//#endif
//#endif

//#if neoforge
@Mod(value = CustomMainMenu.ID, dist = Dist.CLIENT)
public final class ForgeEntry {
	public ForgeEntry(ModContainer container) {
		CustomMainMenu.init();
		container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new ConfigScreen(parent));
	}
}
//#else
@Mod(CustomMainMenu.ID)
public final class ForgeEntry {
	//#if mc >= 260400
	public ForgeEntry(FMLJavaModLoadingContext context) {
	//#else
	public ForgeEntry() {
		ModLoadingContext context = ModLoadingContext.get();
	//#endif
		// Servers without the mod, or with it, are both fine
		//#if mc < 11802
		context.registerExtensionPoint(ExtensionPoint.DISPLAYTEST,
				() -> Pair.of(() -> FMLNetworkConstants.IGNORESERVERONLY, (version, isServer) -> true));
		//#elif mc < 11900
		context.registerExtensionPoint(IExtensionPoint.DisplayTest.class,
				() -> new IExtensionPoint.DisplayTest(() -> "IGNORED", (version, isServer) -> true));
		//#endif
		if (FMLEnvironment.dist == Dist.CLIENT) Client.init(context);
	}

	/** Separate class, so that a server never loads client classes. */
	private static final class Client {
		static void init(ModLoadingContext context) {
			CustomMainMenu.init();
			//#if mc >= 11900
			context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
					() -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> new ConfigScreen(parent)));
			//#elif mc >= 11802
			context.registerExtensionPoint(ConfigGuiHandler.ConfigGuiFactory.class,
					() -> new ConfigGuiHandler.ConfigGuiFactory((minecraft, parent) -> new ConfigScreen(parent)));
			//#else
			context.registerExtensionPoint(ExtensionPoint.CONFIGGUIFACTORY, () -> (minecraft, parent) -> new ConfigScreen(parent));
			//#endif
		}
	}
}
//#endif
//#endif
