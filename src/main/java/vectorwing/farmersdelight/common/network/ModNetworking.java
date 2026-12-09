package vectorwing.farmersdelight.common.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import vectorwing.farmersdelight.common.item.SkilletItem;
import vectorwing.farmersdelight.common.network.payload.FlipSkilletPayload;
import vectorwing.farmersdelight.common.network.payload.RichSoilBoostParticlesPayload;
import vectorwing.farmersdelight.common.registry.ModDataComponents;

/**
 * Common-side networking: payload type registration (both directions) and server receivers.
 * The client receiver for {@link RichSoilBoostParticlesPayload} is registered by the client entrypoint
 * ({@code ClientPlayNetworking.registerGlobalReceiver}), and the client sends {@link FlipSkilletPayload#INSTANCE}
 * with {@code ClientPlayNetworking.send}.
 */
public final class ModNetworking
{
	private static boolean registered = false;

	private ModNetworking() {
	}

	public static void register() {
		if (registered) return;
		registered = true;

		PayloadTypeRegistry.clientboundPlay().register(RichSoilBoostParticlesPayload.TYPE, RichSoilBoostParticlesPayload.STREAM_CODEC);
		PayloadTypeRegistry.serverboundPlay().register(FlipSkilletPayload.TYPE, FlipSkilletPayload.STREAM_CODEC);

		ServerPlayNetworking.registerGlobalReceiver(FlipSkilletPayload.TYPE, (payload, context) -> {
			// TODO(verify): Fabric 0.169 is expected to run play payload handlers on the server thread; if not, wrap in context.server().execute(..).
			handleFlipSkillet(context.player());
		});
	}

	public static void handleFlipSkillet(ServerPlayer player) {
		ItemStack stack = player.getUseItem();
		if (stack.getItem() instanceof SkilletItem) {
			stack.set(ModDataComponents.SKILLET_FLIP_TIMESTAMP.get(), player.level().getGameTime());
		}
	}

	/**
	 * Sends the rich-soil boost particle payload to every player tracking {@code pos} (replaces NeoForge's
	 * {@code PacketDistributor.sendToPlayersTrackingChunk}).
	 */
	public static void sendRichSoilBoostParticles(ServerLevel level, BlockPos pos) {
		RichSoilBoostParticlesPayload payload = new RichSoilBoostParticlesPayload(pos);
		for (ServerPlayer player : PlayerLookup.tracking(level, pos)) {
			ServerPlayNetworking.send(player, payload);
		}
	}
}
