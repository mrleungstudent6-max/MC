package com.therandomlabs.randompatches.mixin.client.keybindings;

import com.mojang.blaze3d.platform.InputConstants;
import com.therandomlabs.randompatches.client.RPKeyBindings;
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
	@Shadow private InputConstants.Key key;

	@Inject(method = "isDown", at = @At("RETURN"), cancellable = true)
	private void randompatches$secondarySprint(CallbackInfoReturnable<Boolean> info) {
		KeyMapping secondary = RPKeyBindings.secondarySprint;
		if (secondary == null || info.getReturnValue()) return;
		Options options = Minecraft.getInstance().options;
		if (options == null || (Object) this != options.keySprint) return;
		// On the same key as walking forward, it is only for double-tapping
		if (!secondary.saveString().equals(options.keyUp.saveString()) && secondary.isDown()) info.setReturnValue(true);
	}

	@Inject(method = "same", at = @At("HEAD"), cancellable = true)
	private void randompatches$noConflict(KeyMapping other, CallbackInfoReturnable<Boolean> info) {
		if (RPKeyBindings.mayShareKey((KeyMapping) (Object) this, other)) info.setReturnValue(false);
	}

	//#if fabric
	@Shadow @Final private static Map<String, KeyMapping> ALL;
	@Shadow @Final private static Map<InputConstants.Key, KeyMapping> MAP;
	@Shadow private int clickCount;

	/** Minecraft only updates the last binding that uses the key; Forge already updates all. */
	@Inject(method = "set", at = @At("TAIL"))
	private static void randompatches$setAll(InputConstants.Key key, boolean down, CallbackInfo info) {
		KeyMapping done = MAP.get(key);
		for (KeyMapping mapping : ALL.values()) {
			if (mapping != done && ((KeyMappingMixin) (Object) mapping).key.equals(key)) mapping.setDown(down);
		}
	}

	/** The new bindings must not take clicks away from others. */
	@Inject(method = "click", at = @At("TAIL"))
	private static void randompatches$clickHidden(InputConstants.Key key, CallbackInfo info) {
		if (!RPKeyBindings.isOurs(MAP.get(key))) return;
		for (KeyMapping mapping : ALL.values()) {
			KeyMappingMixin other = (KeyMappingMixin) (Object) mapping;
			if (!RPKeyBindings.isOurs(mapping) && other.key.equals(key)) {
				other.clickCount++;
				return;
			}
		}
	}
	//#endif
}
