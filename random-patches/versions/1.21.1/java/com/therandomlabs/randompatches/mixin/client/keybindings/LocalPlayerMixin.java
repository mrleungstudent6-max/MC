package com.therandomlabs.randompatches.mixin.client.keybindings;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import com.therandomlabs.randompatches.client.KeyBindingHandler;
import net.minecraft.client.player.LocalPlayer;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
	/** Double-tap sprinting is possible on the ground and under water; flying is treated like the latter. */
	@Redirect(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isUnderWater()Z", ordinal = 0))
	private boolean randompatches$sprintWhileFlying(LocalPlayer player) {
		return player.isUnderWater() || player.getAbilities().flying && RandomPatches.config().keyBindings.doubleTapSprintingWhileFlying;
	}

	/** The first call is the one for double-tapping. */
	@Redirect(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;setSprinting(Z)V", ordinal = 0))
	private void randompatches$doubleTap(LocalPlayer player, boolean sprinting) {
		if (KeyBindingHandler.SECONDARY_SPRINT == null || KeyBindingHandler.SECONDARY_SPRINT.isDown() || player.input == null
				|| net.minecraft.client.Minecraft.getInstance().options.keySprint.isDown()) player.setSprinting(sprinting);
	}

	/** Sent while riding; the server dismounts the player if it is true. */
	@ModifyArg(method = "tick", index = 3, at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/game/ServerboundPlayerInputPacket;<init>(FFZZ)V"))
	private boolean randompatches$dismount(boolean sneaking) {
		return KeyBindingHandler.DISMOUNT == null ? sneaking : KeyBindingHandler.DISMOUNT.isDown();
	}
}
