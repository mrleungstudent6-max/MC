package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {
	/** Rounding errors lead to values above 1, then the angle is NaN and the player disappears. */
	@ModifyArg(method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V",
			at = @At(value = "INVOKE", target = "Ljava/lang/Math;acos(D)D", remap = false))
	private double randompatches$validCosine(double value) {
		return RandomPatches.config().clientBugFixes.fixInvisiblePlayerModel ? Math.max(-1, Math.min(value, 1)) : value;
	}
}
