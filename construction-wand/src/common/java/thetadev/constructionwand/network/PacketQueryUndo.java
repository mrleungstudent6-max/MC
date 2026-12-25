package thetadev.constructionwand.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import thetadev.constructionwand.ConstructionWand;

/** Client -> Server: state of the OPT key */
public record PacketQueryUndo(boolean undoPressed) implements CustomPacketPayload
{
    public static final Type<PacketQueryUndo> TYPE = new Type<>(ConstructionWand.loc("query_undo"));
    public static final StreamCodec<FriendlyByteBuf, PacketQueryUndo> CODEC = CustomPacketPayload.codec(
            (msg, buf) -> buf.writeBoolean(msg.undoPressed), buf -> new PacketQueryUndo(buf.readBoolean()));

    public void handle(ServerPlayer player) {
        ConstructionWand.instance.undoHistory.updateClient(player, undoPressed);
    }

    @Override
    public Type<PacketQueryUndo> type() {
        return TYPE;
    }
}
