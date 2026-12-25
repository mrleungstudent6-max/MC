package thetadev.constructionwand.neoforge;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.level.BlockEvent;
//#if MC >= 260100
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
//#endif
import net.neoforged.neoforge.network.PacketDistributor;
import thetadev.constructionwand.containers.ContainerManager;
import thetadev.constructionwand.platform.Platform;

import java.nio.file.Path;

public class NeoForgePlatform implements Platform
{
    @Override
    public Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public boolean isClient() {
        //#if MC >= 12109
        return FMLEnvironment.getDist().isClient();
        //#else
        return FMLEnvironment.dist.isClient();
        //#endif
    }

    @Override
    public void sendToServer(CustomPacketPayload payload) {
        ConstructionWandNeoForgeClient.sendToServer(payload);
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        if(player.connection.hasChannel(payload)) PacketDistributor.sendToPlayer(player, payload);
    }

    @Override
    public boolean mayBreak(Level world, Player player, BlockPos pos, BlockState state) {
        //#if MC >= 260100
        return !NeoForge.EVENT_BUS.post(new BreakBlockEvent(world, pos, state, player)).isCanceled();
        //#else
        return !NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(world, pos, state, player)).isCanceled();
        //#endif
    }

    @Override
    public boolean setBlock(Level world, Player player, BlockPos pos, BlockState state) {
        BlockState previous = world.getBlockState(pos);
        BlockSnapshot snapshot = BlockSnapshot.create(world.dimension(), world, pos);
        if(!world.setBlockAndUpdate(pos, state)) return false;

        if(NeoForge.EVENT_BUS.post(new BlockEvent.EntityPlaceEvent(snapshot, state, player)).isCanceled()) {
            world.setBlockAndUpdate(pos, previous);
            return false;
        }
        return true;
    }

    @Override
    public void registerContainers(ContainerManager manager) {
        manager.register(new HandlerCapability());
    }
}
