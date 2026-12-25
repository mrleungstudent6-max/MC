package thetadev.constructionwand.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import thetadev.constructionwand.ConstructionWand;
import thetadev.constructionwand.config.ConfigServer;

/** Server -> Client: gameplay config, sent on login and whenever it is changed */
public record PacketServerConfig(String json) implements CustomPacketPayload
{
    private static final int MAX_LENGTH = 1 << 18;

    public static final Type<PacketServerConfig> TYPE = new Type<>(ConstructionWand.loc("server_config"));
    public static final StreamCodec<FriendlyByteBuf, PacketServerConfig> CODEC = CustomPacketPayload.codec(
            (msg, buf) -> buf.writeUtf(msg.json, MAX_LENGTH), buf -> new PacketServerConfig(buf.readUtf(MAX_LENGTH)));

    public static PacketServerConfig current() {
        return new PacketServerConfig(ConfigServer.CONFIG.toNetwork());
    }

    @Override
    public Type<PacketServerConfig> type() {
        return TYPE;
    }
}
