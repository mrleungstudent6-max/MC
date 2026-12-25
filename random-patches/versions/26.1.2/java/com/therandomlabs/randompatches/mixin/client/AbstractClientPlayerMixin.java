package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.client.ContributorCapes;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {
	@Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
	private void randompatches$contributorCape(CallbackInfoReturnable<PlayerSkin> info) {
		PlayerSkin skin = ContributorCapes.apply(((AbstractClientPlayer) (Object) this).getUUID(), info.getReturnValue());
		if (skin != info.getReturnValue()) info.setReturnValue(skin);
	}
}
