package dev.kosmx.playerAnim.fabric.client;

import dev.kosmx.playerAnim.demo.DemoCommand;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import org.jetbrains.annotations.ApiStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@ApiStatus.Internal
public class FabricClientInitializer implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("player-animator");

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) -> DemoCommand.register(dispatcher));
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(PlayerAnimationRegistry.KEY,
                (ResourceManagerReloadListener) PlayerAnimationRegistry::resourceLoaderCallback);
    }
}
