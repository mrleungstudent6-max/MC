package com.therandomlabs.randompatches.mixin.client.keybindings;

import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.client.RPKeyBindings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** While riding, the dismount key takes the place of the sneak key. */
@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin extends ClientInput {
	@Inject(method = "tick", at = @At("TAIL"))
	private void randompatches$dismount(CallbackInfo info) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null || !player.isPassenger() || !RandomPatches.config().keyBindings.dismount) return;
		Input input = keyPresses;
		keyPresses = new Input(input.forward(), input.backward(), input.left(), input.right(), input.jump(), RPKeyBindings.DISMOUNT.isDown(), input.sprint());
	}
}
