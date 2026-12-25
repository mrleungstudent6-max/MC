package com.therandomlabs.randompatches.mixin.client.keybindings;

import com.therandomlabs.randompatches.client.RPKeyMappings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin {
	/** While riding, the shift input only means "dismount". */
	@ModifyArg(method = "tick", index = 5, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Input;<init>(ZZZZZZZ)V"))
	private boolean randompatches$dismount(boolean shift) {
		Minecraft minecraft = Minecraft.getInstance();
		return RPKeyMappings.DISMOUNT != null && minecraft.player != null && minecraft.player.isPassenger() ? RPKeyMappings.DISMOUNT.isDown() : shift;
	}

	/** On another key than "forward", the secondary sprint key works like the sprint key. */
	@ModifyArg(method = "tick", index = 6, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Input;<init>(ZZZZZZZ)V"))
	private boolean randompatches$sprint(boolean sprint) {
		return sprint || RPKeyMappings.SECONDARY_SPRINT != null && RPKeyMappings.SECONDARY_SPRINT.isDown()
				&& !RPKeyMappings.SECONDARY_SPRINT.saveString().equals(Minecraft.getInstance().options.keyUp.saveString());
	}
}
