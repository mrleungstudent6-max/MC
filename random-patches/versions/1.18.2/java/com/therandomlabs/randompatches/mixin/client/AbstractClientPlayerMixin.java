package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.client.ContributorCapes;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {
	@Inject(method = {"getCloakTextureLocation", "getElytraTextureLocation"}, at = @At("RETURN"), cancellable = true)
	private void randompatches$contributorCape(CallbackInfoReturnable<Identifier> info) {
		if (info.getReturnValue() == null && ContributorCapes.has(((AbstractClientPlayer) (Object) this).getUUID())) info.setReturnValue(ContributorCapes.CAPE);
	}
}
