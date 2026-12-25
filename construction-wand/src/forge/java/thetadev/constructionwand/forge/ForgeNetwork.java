package thetadev.constructionwand.forge;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import thetadev.constructionwand.ConstructionWand;
import thetadev.constructionwand.network.PacketQueryUndo;
import thetadev.constructionwand.network.PacketServerConfig;
import thetadev.constructionwand.network.PacketUndoBlocks;
import thetadev.constructionwand.network.PacketWandOption;

final class ForgeNetwork
{
    static Channel<CustomPacketPayload> channel;

    private ForgeNetwork() {
    }

    static void register() {
        channel = ChannelBuilder.named(ConstructionWand.loc("main")).networkProtocolVersion(1).payloadChannel()
                .play()
                .serverbound()
                .addMain(PacketQueryUndo.TYPE, codec(PacketQueryUndo.CODEC), (msg, ctx) -> msg.handle(ctx.getSender()))
                .addMain(PacketWandOption.TYPE, codec(PacketWandOption.CODEC), (msg, ctx) -> msg.handle(ctx.getSender()))
                .clientbound()
                .addMain(PacketUndoBlocks.TYPE, codec(PacketUndoBlocks.CODEC), (msg, ctx) -> ConstructionWandForgeClient.handle(msg))
                .addMain(PacketServerConfig.TYPE, codec(PacketServerConfig.CODEC), (msg, ctx) -> ConstructionWandForgeClient.handle(msg))
                .build();
    }

    private static <T> StreamCodec<RegistryFriendlyByteBuf, T> codec(StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
        return codec.cast();
    }
}
