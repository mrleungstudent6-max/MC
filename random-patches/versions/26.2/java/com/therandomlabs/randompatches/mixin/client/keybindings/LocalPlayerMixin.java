package com.therandomlabs.randompatches.mixin.client.keybindings;

import com.therandomlabs.randompatches.client.RPKeyMappings;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
	/** Double-tapping "forward" only sprints if the secondary sprint key is the same key. */
	@Redirect(method = "aiStep", at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/player/LocalPlayer;setSprinting(Z)V"))
	private void randompatches$doubleTap(LocalPlayer player, boolean sprinting) {
		if (RPKeyMappings.SECONDARY_SPRINT == null || RPKeyMappings.SECONDARY_SPRINT.isDown()) player.setSprinting(sprinting);
	}
}
