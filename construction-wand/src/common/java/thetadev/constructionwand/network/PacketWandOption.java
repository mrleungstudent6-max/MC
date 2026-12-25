package thetadev.constructionwand.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import thetadev.constructionwand.ConstructionWand;
import thetadev.constructionwand.basics.WandUtil;
import thetadev.constructionwand.basics.option.IOption;
import thetadev.constructionwand.basics.option.WandOptions;
import thetadev.constructionwand.items.wand.ItemWand;

/** Client -> Server: change an option of the held wand */
public record PacketWandOption(String key, String value, boolean notifyPlayer) implements CustomPacketPayload
{
    public static final Type<PacketWandOption> TYPE = new Type<>(ConstructionWand.loc("wand_option"));
    public static final StreamCodec<FriendlyByteBuf, PacketWandOption> CODEC = CustomPacketPayload.codec(
            (msg, buf) -> {
                buf.writeUtf(msg.key, 100);
                buf.writeUtf(msg.value, 100);
                buf.writeBoolean(msg.notifyPlayer);
            }, buf -> new PacketWandOption(buf.readUtf(100), buf.readUtf(100), buf.readBoolean()));

    public static PacketWandOption of(IOption<?> option, boolean notify) {
        return new PacketWandOption(option.getKey(), option.getValueString(), notify);
    }

    public void handle(ServerPlayer player) {
        ItemStack wand = WandUtil.holdingWand(player);
        if(wand == null) return;
        WandOptions options = new WandOptions(wand);

        IOption<?> option = options.get(key);
        if(option == null) return;
        option.setValueString(value);

        if(notifyPlayer) ItemWand.optionMessage(player, option);
        player.getInventory().setChanged();
    }

    @Override
    public Type<PacketWandOption> type() {
        return TYPE;
    }
}
