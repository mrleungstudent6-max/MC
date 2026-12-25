package com.therandomlabs.randompatches.mixin.client.keybindings;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import com.mojang.blaze3d.platform.InputConstants;
import com.therandomlabs.randompatches.client.KeyBindingHandler;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;

@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin {
	//#if fabric
	@Shadow
	@Final
	private static Map<String, KeyMapping> ALL;

	@Shadow
	private InputConstants.Key key;

	/** Vanilla only presses one of the key bindings with the same key. */
	@Inject(method = "set", at = @At("HEAD"), cancellable = true)
	private static void randompatches$pressAll(InputConstants.Key key, boolean down, CallbackInfo info) {
		for (KeyMapping mapping : ALL.values()) {
			if (((KeyMappingMixin) (Object) mapping).key.equals(key)) mapping.setDown(down);
		}
		info.cancel();
	}
	//#endif

	/** The secondary sprint key also works as sprint key, unless it is the same as the forward key. */
	@Inject(method = "isDown", at = @At("RETURN"), cancellable = true)
	private void randompatches$sprint(CallbackInfoReturnable<Boolean> info) {
		if (info.getReturnValue() || KeyBindingHandler.SECONDARY_SPRINT == null) return;
		Options options = Minecraft.getInstance().options;
		if (options == null || (Object) this != options.keySprint) return;
		if (!KeyBindingHandler.SECONDARY_SPRINT.saveString().equals(options.keyUp.saveString()) && KeyBindingHandler.SECONDARY_SPRINT.isDown()) info.setReturnValue(true);
	}

	@Inject(method = "same", at = @At("HEAD"), cancellable = true)
	private void randompatches$noConflict(KeyMapping other, CallbackInfoReturnable<Boolean> info) {
		if (KeyBindingHandler.mayShareKey((KeyMapping) (Object) this, other)) info.setReturnValue(false);
	}
}
