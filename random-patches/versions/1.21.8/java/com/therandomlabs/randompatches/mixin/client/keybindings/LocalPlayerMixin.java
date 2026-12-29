package com.therandomlabs.randompatches.mixin.client.keybindings;

import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import com.therandomlabs.randompatches.client.KeyBindingHandler;
import net.minecraft.client.player.LocalPlayer;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
	/** The first call is the one for double-tapping. */
	@Redirect(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;setSprinting(Z)V", ordinal = 0))
	private void randompatches$doubleTap(LocalPlayer player, boolean sprinting) {
		if (KeyBindingHandler.SECONDARY_SPRINT == null || KeyBindingHandler.SECONDARY_SPRINT.isDown() || player.input == null
				|| net.minecraft.client.Minecraft.getInstance().options.keySprint.isDown()) player.setSprinting(sprinting);
	}
}
