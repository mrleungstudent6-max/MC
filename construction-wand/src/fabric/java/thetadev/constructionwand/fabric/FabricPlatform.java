package thetadev.constructionwand.fabric;

import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import thetadev.constructionwand.containers.ContainerManager;
import thetadev.constructionwand.platform.Platform;

import java.nio.file.Path;

public class FabricPlatform implements Platform
{
    @Override
    public Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public boolean isClient() {
        return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
    }

    @Override
    public void sendToServer(CustomPacketPayload payload) {
        ConstructionWandFabricClient.sendToServer(payload);
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        if(ServerPlayNetworking.canSend(player, payload.type())) ServerPlayNetworking.send(player, payload);
    }

    @Override
    public boolean mayBreak(Level world, Player player, BlockPos pos, BlockState state) {
        return PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(world, player, pos, state, world.getBlockEntity(pos));
    }

    @Override
    public boolean setBlock(Level world, Player player, BlockPos pos, BlockState state) {
        // Fabric has no block place event
        return world.setBlockAndUpdate(pos, state);
    }

    @Override
    public void registerContainers(ContainerManager manager) {
        manager.register(new HandlerItemStorage());
    }
}
