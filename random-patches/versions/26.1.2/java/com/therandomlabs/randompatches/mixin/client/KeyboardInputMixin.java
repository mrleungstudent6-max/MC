package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.client.KeyBindings;
import net.minecraft.client.player.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin {
	@ModifyArg(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Input;<init>(ZZZZZZZ)V"), index = 5)
	private boolean randompatches$dismount(boolean sneak) {
		return KeyBindings.sneak(sneak);
	}

	@ModifyArg(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Input;<init>(ZZZZZZZ)V"), index = 6)
	private boolean randompatches$sprint(boolean sprint) {
		return sprint || KeyBindings.isSecondarySprintDown();
	}
}
