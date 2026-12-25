package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.world.level.block.entity.TheEndPortalBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** MC-3366; vanilla only draws the top and the bottom. */
@Mixin(TheEndPortalBlockEntity.class)
public abstract class TheEndPortalBlockEntityMixin {
	@Inject(method = "shouldRenderFace", at = @At("HEAD"), cancellable = true)
	private void randompatches$allSides(CallbackInfoReturnable<Boolean> info) {
		if (RandomPatches.config().clientBugFixes.fixEndPortalsOnlyRenderingFromAbove) info.setReturnValue(true);
	}
}
