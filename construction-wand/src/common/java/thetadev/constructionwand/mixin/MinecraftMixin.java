package thetadev.constructionwand.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import thetadev.constructionwand.client.ClientHooks;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin
{
    @Inject(method = "tick", at = @At("TAIL"))
    private void constructionwand$tick(CallbackInfo ci) {
        ClientHooks.onTick();
    }

    @Inject(method = "startAttack", at = @At("HEAD"))
    private void constructionwand$startAttack(CallbackInfoReturnable<Boolean> cir) {
        ClientHooks.onLeftClick();
    }
}
