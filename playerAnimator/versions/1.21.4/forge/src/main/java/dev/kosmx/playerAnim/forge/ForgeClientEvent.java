package dev.kosmx.playerAnim.forge;

import dev.kosmx.playerAnim.demo.DemoCommand;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public class ForgeClientEvent {
    static void register(FMLJavaModLoadingContext context) {
        context.getModEventBus().addListener(ForgeClientEvent::resourceLoadingListener);
        MinecraftForge.EVENT_BUS.addListener((RegisterClientCommandsEvent event) -> DemoCommand.register(event.getDispatcher()));
    }

    private static void resourceLoadingListener(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) PlayerAnimationRegistry::resourceLoaderCallback);
    }
}
