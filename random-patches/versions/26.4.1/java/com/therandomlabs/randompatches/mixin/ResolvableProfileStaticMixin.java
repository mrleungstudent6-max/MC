package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.util.HeadStacking;
import net.minecraft.world.item.component.ResolvableProfile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** MC-100044: heads of the same player have different profiles when the signature or timestamp of the skin is different. */
@Mixin(ResolvableProfile.Static.class)
public abstract class ResolvableProfileStaticMixin {
	@Inject(method = "equals", at = @At("RETURN"), cancellable = true)
	private void randompatches$equals(Object other, CallbackInfoReturnable<Boolean> info) {
		if (!info.getReturnValueZ() && other instanceof ResolvableProfile.Static profile
				&& HeadStacking.same((ResolvableProfile) (Object) this, profile)) info.setReturnValue(true);
	}

	@Inject(method = "hashCode", at = @At("HEAD"), cancellable = true)
	private void randompatches$hashCode(CallbackInfoReturnable<Integer> info) {
		// Has to be the same for equal profiles in every mode
		info.setReturnValue(((ResolvableProfile) (Object) this).partialProfile().id().hashCode());
	}
}
