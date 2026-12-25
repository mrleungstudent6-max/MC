package com.therandomlabs.randompatches.mixin.client.keybindings;

import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.client.KeyBindingHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin extends ClientInput {
	/** The server lets a player dismount when the sneak key is reported. */
	@Inject(method = "tick", at = @At("TAIL"))
	private void randompatches$dismount(CallbackInfo info) {
		Minecraft minecraft = Minecraft.getInstance();
		if (!RandomPatches.config().keyBindings.dismount || minecraft.player == null || !minecraft.player.isPassenger()) return;
		Input keys = keyPresses;
		keyPresses = new Input(keys.forward(), keys.backward(), keys.left(), keys.right(), keys.jump(), KeyBindingHandler.DISMOUNT.isDown(), keys.sprint());
	}
}
