package com.therandomlabs.randompatches.mixin.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.therandomlabs.randompatches.client.RPKeys;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin {
	//#if fabric
	@Shadow @Final private static Map<String, KeyMapping> ALL;

	/** Normally only the last key binding with this key is pressed. Forge changes that by itself. */
	@Inject(method = "set", at = @At("HEAD"), cancellable = true)
	private static void randompatches$setAll(InputConstants.Key key, boolean down, CallbackInfo info) {
		for (KeyMapping mapping : ALL.values()) if (RPKeys.key(mapping).equals(key)) mapping.setDown(down);
		info.cancel();
	}
	//#endif

	/** The secondary sprint key works like the sprint key, unless it is the forward key (then: double tap). */
	@Inject(method = "isDown", at = @At("RETURN"), cancellable = true)
	private void randompatches$sprint(CallbackInfoReturnable<Boolean> info) {
		if (info.getReturnValueZ() || RPKeys.secondarySprint == null) return;
		Options options = Minecraft.getInstance().options;
		if (options != null && (Object) this == options.keySprint && RPKeys.secondarySprint.isDown()
				&& !RPKeys.key(RPKeys.secondarySprint).equals(RPKeys.key(options.keyUp))) info.setReturnValue(true);
	}

	/** Used by the controls screen to show conflicts. */
	@Inject(method = "same", at = @At("HEAD"), cancellable = true)
	private void randompatches$noConflict(KeyMapping other, CallbackInfoReturnable<Boolean> info) {
		Options options = Minecraft.getInstance().options;
		if (options == null) return;
		if (randompatches$pair(other, RPKeys.secondarySprint, options.keyUp) || randompatches$pair(other, RPKeys.dismount, options.keyShift)) info.setReturnValue(false);
	}

	private boolean randompatches$pair(KeyMapping other, KeyMapping first, KeyMapping second) {
		return first != null && ((Object) this == first && other == second || (Object) this == second && other == first);
	}
}
