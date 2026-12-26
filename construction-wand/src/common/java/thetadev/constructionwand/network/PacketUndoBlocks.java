package thetadev.constructionwand.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import thetadev.constructionwand.ConstructionWand;

import java.util.HashSet;
import java.util.Set;

/** Server -> Client: blocks that can be undone */
public record PacketUndoBlocks(Set<BlockPos> undoBlocks) implements CustomPacketPayload
{
    public static final Type<PacketUndoBlocks> TYPE = new Type<>(ConstructionWand.loc("undo_blocks"));
    public static final StreamCodec<FriendlyByteBuf, PacketUndoBlocks> CODEC = CustomPacketPayload.codec(
            (msg, buf) -> {
                buf.writeVarInt(msg.undoBlocks.size());
                for(BlockPos pos : msg.undoBlocks) buf.writeLong(pos.asLong());
            }, buf -> {
                int size = buf.readVarInt();
                Set<BlockPos> undoBlocks = new HashSet<>();
                for(int i = 0; i < size; i++) undoBlocks.add(BlockPos.of(buf.readLong()));
                return new PacketUndoBlocks(undoBlocks);
            });

    @Override
    public Type<PacketUndoBlocks> type() {
        return TYPE;
    }
}
