package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.util.PlayerHeads;
import net.minecraft.world.item.component.ResolvableProfile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ResolvableProfile.Static.class)
public abstract class ResolvableProfileMixin {
	@Inject(method = "equals", at = @At("RETURN"), cancellable = true)
	private void randompatches$equals(Object other, CallbackInfoReturnable<Boolean> info) {
		if (!info.getReturnValue() && other instanceof ResolvableProfile.Static profile
				&& PlayerHeads.canStack((ResolvableProfile) (Object) this, profile)) info.setReturnValue(true);
	}

	/** Has to be the same for equal profiles. */
	@Inject(method = "hashCode", at = @At("HEAD"), cancellable = true)
	private void randompatches$hashCode(CallbackInfoReturnable<Integer> info) {
		Integer hash = PlayerHeads.hash((ResolvableProfile) (Object) this);
		if (hash != null) info.setReturnValue(hash);
	}
}
