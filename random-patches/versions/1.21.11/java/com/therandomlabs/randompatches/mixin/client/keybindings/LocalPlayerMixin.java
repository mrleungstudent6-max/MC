package com.therandomlabs.randompatches.mixin.client.keybindings;

import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.client.KeyBindingHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
	/** The first call is for a double tap of the forward key. */
	@Redirect(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;setSprinting(Z)V", ordinal = 0))
	private void randompatches$doubleTap(LocalPlayer player, boolean sprinting) {
		if (!RandomPatches.config().keyBindings.secondarySprint || KeyBindingHandler.SECONDARY_SPRINT.isDown()) player.setSprinting(sprinting);
	}
}
