//#if !fabric
package com.therandomlabs.randompatches.loader;

import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.client.ConfigScreen;
//#if neoforge
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
//#if mc >= 12100
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
//#else
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.ConfigScreenHandler;
//#endif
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
//#else
import net.minecraftforge.client.ConfigGuiHandler;
import net.minecraftforge.fml.IExtensionPoint;
//#endif
//#endif

@Mod(RandomPatches.MOD_ID)
public final class ForgeEntry {
	//#if neoforge && mc < 12100
	public ForgeEntry(ModContainer container) {
		RandomPatches.init();
		if (FMLEnvironment.dist == Dist.CLIENT) Client.init(container);
	}

	/** Separate class, so that a server never loads client classes. */
	private static final class Client {
		static void init(ModContainer container) {
			container.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
					() -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> new ConfigScreen(parent)));
		}
	}
	//#elif neoforge
	public ForgeEntry() {
		RandomPatches.init();
	}

	@Mod(value = RandomPatches.MOD_ID, dist = Dist.CLIENT)
	public static final class Client {
		public Client(ModContainer container) {
			container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new ConfigScreen(parent));
		}
	}
	//#else
	//#if mc >= 260400
	public ForgeEntry(FMLJavaModLoadingContext context) {
	//#else
	public ForgeEntry() {
		ModLoadingContext context = ModLoadingContext.get();
	//#endif
		//#if mc < 11900
		context.registerExtensionPoint(IExtensionPoint.DisplayTest.class,
				() -> new IExtensionPoint.DisplayTest(() -> "IGNORED", (version, isServer) -> true));
		//#endif
		RandomPatches.init();
		if (FMLEnvironment.dist == Dist.CLIENT) Client.init(context);
	}

	/** Separate class, so that a server never loads client classes. */
	private static final class Client {
		static void init(ModLoadingContext context) {
			//#if mc >= 11900
			context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
					() -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> new ConfigScreen(parent)));
			//#else
			context.registerExtensionPoint(ConfigGuiHandler.ConfigGuiFactory.class,
					() -> new ConfigGuiHandler.ConfigGuiFactory((minecraft, parent) -> new ConfigScreen(parent)));
			//#endif
		}
	}
	//#endif
}
//#endif
