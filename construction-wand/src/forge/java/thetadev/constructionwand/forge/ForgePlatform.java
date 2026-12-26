package thetadev.constructionwand.forge;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
//#if MC < 12106
import net.minecraftforge.common.MinecraftForge;
//#else
import net.minecraftforge.common.util.Result;
//#endif
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.PacketDistributor;
import thetadev.constructionwand.containers.ContainerManager;
import thetadev.constructionwand.platform.Platform;

import java.nio.file.Path;

public class ForgePlatform implements Platform
{
    @Override
    public Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public boolean isClient() {
        return FMLEnvironment.dist.isClient();
    }

    @Override
    public void sendToServer(CustomPacketPayload payload) {
        ForgeNetwork.channel.send(payload, PacketDistributor.SERVER.noArg());
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        if(player.connection != null && ForgeNetwork.channel.isRemotePresent(player.connection.getConnection()))
            ForgeNetwork.channel.send(payload, PacketDistributor.PLAYER.with(player));
    }

    @Override
    public boolean mayBreak(Level world, Player player, BlockPos pos, BlockState state) {
        //#if MC >= 12106
        return !BlockEvent.BreakEvent.BUS.post(new BlockEvent.BreakEvent(world, pos, state, player, Result.DEFAULT));
        //#else
        return !MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(world, pos, state, player));
        //#endif
    }

    @Override
    public boolean setBlock(Level world, Player player, BlockPos pos, BlockState state) {
        BlockState previous = world.getBlockState(pos);
        BlockSnapshot snapshot = BlockSnapshot.create(world.dimension(), world, pos);
        if(!world.setBlockAndUpdate(pos, state)) return false;

        BlockEvent.EntityPlaceEvent event = new BlockEvent.EntityPlaceEvent(snapshot, state, player);
        //#if MC >= 12106
        boolean cancelled = BlockEvent.EntityPlaceEvent.BUS.post(event);
        //#else
        boolean cancelled = MinecraftForge.EVENT_BUS.post(event);
        //#endif
        if(cancelled) {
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
