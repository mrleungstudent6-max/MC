package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {
	/** Rounding errors can make the cosine larger than 1; then the angle is NaN and the player invisible. */
	@Redirect(method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFF)V", at = @At(value = "INVOKE", target = "Ljava/lang/Math;acos(D)D", remap = false))
	private double randompatches$acos(double cosine) {
		return Math.acos(RandomPatches.config().clientBugFixes.fixInvisiblePlayerModel ? Math.max(-1, Math.min(1, cosine)) : cosine);
	}
}
