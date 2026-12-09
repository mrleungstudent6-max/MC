package vectorwing.farmersdelight.common.network;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import vectorwing.farmersdelight.common.item.SkilletItem;
import vectorwing.farmersdelight.common.network.payload.FlipSkilletPayload;
import vectorwing.farmersdelight.common.network.payload.RichSoilBoostParticlesPayload;
import vectorwing.farmersdelight.common.registry.ModDataComponents;

/** Payload registration (both directions) and server-side handling. The client handler is in the client package. */
public final class ModNetworking
{
	private ModNetworking() {
	}

	public static void register(IEventBus modBus) {
		modBus.addListener(ModNetworking::onRegisterPayloads);
	}

	private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
		var registrar = event.registrar("1");
		registrar.playToClient(RichSoilBoostParticlesPayload.TYPE, RichSoilBoostParticlesPayload.STREAM_CODEC,
				(payload, context) -> vectorwing.farmersdelight.client.ClientPayloadHandlers.richSoilBoost(payload));
		registrar.playToServer(FlipSkilletPayload.TYPE, FlipSkilletPayload.STREAM_CODEC,
				(payload, context) -> handleFlipSkillet((ServerPlayer) context.player()));
	}

	public static void handleFlipSkillet(ServerPlayer player) {
		ItemStack stack = player.getUseItem();
		if (stack.getItem() instanceof SkilletItem) {
			stack.set(ModDataComponents.SKILLET_FLIP_TIMESTAMP.get(), player.level().getGameTime());
		}
	}

	public static void sendRichSoilBoostParticles(ServerLevel level, BlockPos pos) {
		PacketDistributor.sendToPlayersTrackingChunk(level, ChunkPos.containing(pos), new RichSoilBoostParticlesPayload(pos));
	}
}
