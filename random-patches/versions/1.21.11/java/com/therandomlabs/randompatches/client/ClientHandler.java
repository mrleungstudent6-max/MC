package com.therandomlabs.randompatches.client;

import com.mojang.blaze3d.platform.IconSet;
import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.config.RPConfig;
import com.therandomlabs.randompatches.mixin.client.ItemBlockRenderTypesAccessor;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.world.level.block.Blocks;

public final class ClientHandler {
	private ClientHandler() {}

	/** At the end of the constructor of Minecraft. */
	public static void init() {
		updateCauldron();
		if (RandomPatches.config().client.contributorCapes) ContributorCapes.download();
	}

	public static void onConfigChanged() {
		Minecraft minecraft = Minecraft.getInstance();
		updateCauldron();
		if (RandomPatches.config().client.contributorCapes) ContributorCapes.download();
		minecraft.updateTitle();
		try {
			minecraft.getWindow().setIcon(minecraft.getVanillaPackResources(), SharedConstants.getCurrentVersion().stable() ? IconSet.RELEASE : IconSet.SNAPSHOT);
		} catch (IOException e) {
			RandomPatches.logger.error("Could not set the window icon", e);
		}
	}

	/** Chunks which are already drawn change after F3 + A. */
	private static void updateCauldron() {
		if (RandomPatches.config().clientBugFixes.fixWaterInCauldronsRenderingAsOpaque) {
			ItemBlockRenderTypesAccessor.randompatches$layers().put(Blocks.WATER_CAULDRON, ChunkSectionLayer.TRANSLUCENT);
		} else {
			ItemBlockRenderTypesAccessor.randompatches$layers().remove(Blocks.WATER_CAULDRON);
		}
		//#if forge
		var cauldron = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getDelegateOrThrow(Blocks.WATER_CAULDRON);
		if (RandomPatches.config().clientBugFixes.fixWaterInCauldronsRenderingAsOpaque) {
			ItemBlockRenderTypesAccessor.randompatches$forgeLayers().put(cauldron, java.util.EnumSet.of(ChunkSectionLayer.TRANSLUCENT));
		} else {
			ItemBlockRenderTypesAccessor.randompatches$forgeLayers().remove(cauldron);
		}
		//#endif
	}

	public static String windowTitle(Minecraft minecraft) {
		return WindowTitle.get(activity(minecraft));
	}

	private static String activity(Minecraft minecraft) {
		ClientPacketListener listener = minecraft.getConnection();
		if (listener == null || !listener.getConnection().isConnected()) return null;
		ServerData server = minecraft.getCurrentServer();
		if (minecraft.getSingleplayerServer() != null && !minecraft.getSingleplayerServer().isPublished()) return I18n.get("title.singleplayer");
		if (server != null && server.isRealm()) return I18n.get("title.multiplayer.realms");
		if (minecraft.getSingleplayerServer() == null && (server == null || !server.isLan())) return I18n.get("title.multiplayer.other");
		return I18n.get("title.multiplayer.lan");
	}

	/** The icons from the config, smallest first; empty for the normal ones. */
	public static List<IoSupplier<InputStream>> windowIcons() {
		RPConfig.Window config = RandomPatches.config().window;
		List<IoSupplier<InputStream>> icons = new ArrayList<>();
		if (!config.customIcon) return icons;
		for (String name : new String[] {config.icon16, config.icon32, config.icon256}) {
			if (name.trim().isEmpty()) continue;
			try {
				Path path = Minecraft.getInstance().gameDirectory.toPath().resolve(name.trim().replace('\\', '/'));
				if (Files.isRegularFile(path)) icons.add(IoSupplier.create(path));
				else RandomPatches.logger.error("Window icon {} does not exist", path);
			} catch (InvalidPathException e) {
				RandomPatches.logger.error("Invalid path of a window icon: {}", name);
			}
		}
		return icons;
	}
}
