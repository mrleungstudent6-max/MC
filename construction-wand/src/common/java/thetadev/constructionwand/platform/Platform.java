package thetadev.constructionwand.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import thetadev.constructionwand.containers.ContainerManager;

import java.nio.file.Path;

/** Everything that differs between Fabric, NeoForge and Forge. */
public interface Platform
{
    Path configDir();

    boolean isClient();

    void sendToServer(CustomPacketPayload payload);

    /** Silently does nothing if the client does not have the mod installed. */
    void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);

    /** Fires the loader's block break event. Returns false if another mod (e.g. land claims) forbids it. */
    boolean mayBreak(Level world, Player player, BlockPos pos, BlockState state);

    /**
     * Sets the block and fires the loader's block place event.
     * If the event is cancelled the previous block is restored and false is returned.
     */
    boolean setBlock(Level world, Player player, BlockPos pos, BlockState state);

    /** Registers handlers for modded item containers (loader specific item storage API). */
    void registerContainers(ContainerManager manager);
}
