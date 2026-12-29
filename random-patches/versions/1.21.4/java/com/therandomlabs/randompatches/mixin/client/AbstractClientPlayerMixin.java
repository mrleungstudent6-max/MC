package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import com.therandomlabs.randompatches.client.ContributorCapes;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.PlayerSkin;

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {
	@Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
	private void randompatches$cape(CallbackInfoReturnable<PlayerSkin> info) {
		PlayerSkin skin = info.getReturnValue();
		if (skin.capeTexture() == null && ContributorCapes.has(((AbstractClientPlayer) (Object) this).getUUID())) info.setReturnValue(ContributorCapes.add(skin));
	}
}
