package net.tejty.gamediscs.networking.packet;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.tejty.gamediscs.GameDiscsMod;
import net.tejty.gamediscs.item.custom.GamingConsoleItem;

public record SetBestScorePacket(String game, int score) implements CustomPacketPayload {
    public static final Type<SetBestScorePacket> TYPE = new Type<>(GameDiscsMod.id("update_best_score"));

    public static final StreamCodec<ByteBuf, SetBestScorePacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, SetBestScorePacket::game,
            ByteBufCodecs.INT, SetBestScorePacket::score,
            SetBestScorePacket::new
    );

    /**
     * Saves the score to the console in the hand of the player. Must run on the server thread.
     */
    public void handle(ServerPlayer player) {
        // Same order as the client: main hand first, then offhand
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof GamingConsoleItem console) {
                console.setBestScore(stack, game, score, player);
                return;
            }
        }
    }

    @Override
    public Type<SetBestScorePacket> type() {
        return TYPE;
    }
}
