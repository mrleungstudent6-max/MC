package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.client.RPKeys;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin {
	@Inject(method = "same", at = @At("HEAD"), cancellable = true)
	private void randompatches$noConflict(KeyMapping other, CallbackInfoReturnable<Boolean> info) {
		if (RPKeys.mayShareKey((KeyMapping) (Object) this, other)) info.setReturnValue(false);
	}
}
