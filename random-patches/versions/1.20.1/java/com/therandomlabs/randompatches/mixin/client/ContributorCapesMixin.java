package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.client.ContributorCapes;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public abstract class ContributorCapesMixin {
	@Inject(method = {"getCloakTextureLocation", "getElytraTextureLocation"}, at = @At("RETURN"), cancellable = true)
	private void randompatches$contributorCape(CallbackInfoReturnable<Identifier> info) {
		if (info.getReturnValue() != null) return;
		Identifier cape = ContributorCapes.get(((AbstractClientPlayer) (Object) this).getUUID());
		if (cape != null) info.setReturnValue(cape);
	}
}
