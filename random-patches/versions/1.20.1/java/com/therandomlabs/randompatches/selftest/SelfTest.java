//#if selftest
package com.therandomlabs.randompatches.selftest;

import com.therandomlabs.randompatches.RandomPatches;

/** Unlike the shared one, loads every target separately, so that all broken mixins are reported at once. */
public final class SelfTest {
	private static final String COMMON = "network.Connection$1 server.network.ServerConnectionListener$1 server.network.ServerLoginPacketListenerImpl"
			+ " server.network.ServerGamePacketListenerImpl network.FriendlyByteBuf network.CompressionDecoder network.protocol.game.ServerboundCustomPayloadPacket"
			+ " world.entity.vehicle.Boat world.entity.Entity world.entity.animal.Animal world.level.pathfinder.WalkNodeEvaluator world.item.ItemStack"
			+ " world.level.entity.PersistentEntitySectionManager recipebook.ServerPlaceRecipe commands.Commands util.datafix.DataFixers"
			+ " world.level.storage.LevelStorageSource$LevelStorageAccess";
	private static final String CLIENT = " client.renderer.ItemBlockRenderTypes client.renderer.entity.player.PlayerRenderer world.item.EnchantedBookItem"
			+ " world.level.block.BambooStalkBlock client.Minecraft client.gui.screens.worldselection.WorldOpenFlows client.gui.screens.PauseScreen client.Options"
			+ " client.KeyMapping client.KeyboardHandler client.MouseHandler client.player.LocalPlayer client.multiplayer.ClientPacketListener"
			+ " client.player.AbstractClientPlayer";

	private SelfTest() {}

	public static void run() {
		ClassLoader loader = SelfTest.class.getClassLoader();
		boolean client = loader.getResource("net/minecraft/client/Minecraft.class") != null && !Boolean.getBoolean("randompatches.server");
		//#if fabric
		client = net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType() == net.fabricmc.api.EnvType.CLIENT;
		//#else
		client = net.minecraftforge.fml.loading.FMLEnvironment.dist == net.minecraftforge.api.distmarker.Dist.CLIENT;
		//#endif
		int failed = 0;
		for (String name : (client ? COMMON + CLIENT : COMMON).split(" ")) {
			try {
				Class.forName("net.minecraft." + name, false, loader);
			} catch (Throwable e) {
				failed++;
				Throwable cause = e;
				while (cause.getCause() != null) cause = cause.getCause();
				RandomPatches.logger.error("SELFTEST {}: {}", name, cause.toString());
			}
		}
		if (failed == 0) RandomPatches.logger.info("SELFTEST mixin audit PASSED");
		else RandomPatches.logger.error("SELFTEST mixin audit FAILED ({} classes)", failed);
	}
}
//#endif
