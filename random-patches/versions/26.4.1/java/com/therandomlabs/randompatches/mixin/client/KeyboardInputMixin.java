package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.client.RPKeys;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin {
	/** While riding, sneaking means dismounting. */
	@Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;isDown()Z", ordinal = 5))
	private boolean randompatches$dismount(KeyMapping sneak) {
		LocalPlayer player = Minecraft.getInstance().player;
		return RPKeys.DISMOUNT != null && player != null && player.isPassenger() ? RPKeys.DISMOUNT.isDown() : sneak.isDown();
	}

	/** On the same key as walking forward, it only allows sprinting by double tapping, see LocalPlayerMixin. */
	@Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;isDown()Z", ordinal = 6))
	private boolean randompatches$sprint(KeyMapping sprint) {
		return sprint.isDown() || RPKeys.SECONDARY_SPRINT != null && RPKeys.SECONDARY_SPRINT.isDown()
				&& !RPKeys.SECONDARY_SPRINT.saveString().equals(Minecraft.getInstance().options.keyUp.saveString());
	}
}
