package com.therandomlabs.randompatches.mixin.client.keybindings;

import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.client.ExtraKeys;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
	/** Vanilla only starts to sprint by double-tapping on the ground or under water. */
	@Redirect(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isUnderWater()Z", ordinal = 0))
	private boolean randompatches$sprintWhileFlying(LocalPlayer player) {
		return player.isUnderWater() || RandomPatches.config().keyBindings.doubleTapSprintingWhileFlying && player.getAbilities().flying;
	}

	/** Double-tapping, only with the secondary sprint key. */
	@Redirect(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;setSprinting(Z)V", ordinal = 0))
	private void randompatches$doubleTap(LocalPlayer player, boolean sprinting) {
		if (!ExtraKeys.SECONDARY_SPRINT.active() || ExtraKeys.SECONDARY_SPRINT.mapping.isDown()) player.setSprinting(sprinting);
	}

	@Redirect(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;isDown()Z"))
	private boolean randompatches$secondarySprint(KeyMapping mapping) {
		return mapping.isDown() || mapping == Minecraft.getInstance().options.keySprint && ExtraKeys.isSecondarySprintHeld();
	}

	/** While riding, the server uses this only to dismount. */
	@ModifyArg(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/game/ServerboundPlayerInputPacket;<init>(FFZZ)V"), index = 3)
	private boolean randompatches$dismount(boolean sneaking) {
		return ExtraKeys.DISMOUNT.active() ? ExtraKeys.DISMOUNT.mapping.isDown() : sneaking;
	}
}
