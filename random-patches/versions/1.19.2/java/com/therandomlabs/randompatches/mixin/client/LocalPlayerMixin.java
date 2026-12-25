package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.client.RPKeys;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
	/** The game allows double-tap sprinting only on the ground and under water. */
	@Redirect(method = "aiStep", at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/player/LocalPlayer;isUnderWater()Z"))
	private boolean randompatches$sprintWhileFlying(LocalPlayer player) {
		return player.isUnderWater() || player.getAbilities().flying && RandomPatches.config().keyBindings.doubleTapSprintingWhileFlying;
	}

	/** The first call is the one for double-tapping. */
	@Redirect(method = "aiStep", at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/player/LocalPlayer;setSprinting(Z)V"))
	private void randompatches$doubleTap(LocalPlayer player, boolean sprinting) {
		if (RPKeys.secondarySprint == null || RPKeys.secondarySprint.isDown()) player.setSprinting(sprinting);
	}

	/** Only sent while riding, and only used by the server for getting off. */
	@ModifyArg(method = "tick", index = 3, at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/game/ServerboundPlayerInputPacket;<init>(FFZZ)V"))
	private boolean randompatches$dismount(boolean sneaking) {
		return RPKeys.dismount == null ? sneaking : RPKeys.dismount.isDown();
	}
}
