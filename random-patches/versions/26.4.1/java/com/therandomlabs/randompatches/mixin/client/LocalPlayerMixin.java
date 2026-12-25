package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.client.RPKeys;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
	/** The first call is the one for double tapping forward. */
	@Redirect(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;setSprinting(Z)V", ordinal = 0))
	private void randompatches$doubleTap(LocalPlayer player, boolean sprinting) {
		if (RPKeys.SECONDARY_SPRINT == null || RPKeys.SECONDARY_SPRINT.isDown()) player.setSprinting(sprinting);
	}
}
