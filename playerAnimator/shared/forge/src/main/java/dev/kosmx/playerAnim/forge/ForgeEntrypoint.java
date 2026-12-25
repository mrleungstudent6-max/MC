package dev.kosmx.playerAnim.forge;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
@Mod("playeranimator")
public class ForgeEntrypoint {
    public ForgeEntrypoint(FMLJavaModLoadingContext context) {
        if (FMLEnvironment.dist.isClient()) {
            ForgeClientEvent.register(context); // Separate class, it must not be loaded on a dedicated server
        }
    }
}
