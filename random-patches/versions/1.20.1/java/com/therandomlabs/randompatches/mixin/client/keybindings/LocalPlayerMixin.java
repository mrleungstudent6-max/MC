package com.therandomlabs.randompatches.mixin.client.keybindings;

import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.client.RPKeyBindings;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
	/** The first check is whether double-tapping can start sprinting: on the ground or under water. */
	@Redirect(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isUnderWater()Z", ordinal = 0))
	private boolean randompatches$doubleTapWhileFlying(LocalPlayer player) {
		return player.isUnderWater() || player.getAbilities().flying && RandomPatches.config().keyBindings.doubleTapSprintingWhileFlying;
	}

	@Redirect(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;setSprinting(Z)V", ordinal = 0))
	private void randompatches$doubleTapSprint(LocalPlayer player, boolean sprinting) {
		if (RPKeyBindings.secondarySprint == null || RPKeyBindings.secondarySprint.isDown()) player.setSprinting(sprinting);
	}

	/** While riding, the server uses this value to decide whether the player wants to dismount. */
	@ModifyArg(method = "tick", index = 3, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/network/protocol/game/ServerboundPlayerInputPacket;<init>(FFZZ)V"))
	private boolean randompatches$dismount(boolean sneaking) {
		return RPKeyBindings.dismount == null ? sneaking : RPKeyBindings.dismount.isDown();
	}
}
