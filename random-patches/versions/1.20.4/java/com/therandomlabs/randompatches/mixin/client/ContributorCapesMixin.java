package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.client.ContributorCapes;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public abstract class ContributorCapesMixin {
	@Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
	private void randompatches$contributorCape(CallbackInfoReturnable<PlayerSkin> info) {
		PlayerSkin skin = info.getReturnValue();
		if (skin.capeTexture() != null) return;
		Identifier cape = ContributorCapes.get(((AbstractClientPlayer) (Object) this).getUUID());
		if (cape != null) info.setReturnValue(new PlayerSkin(skin.texture(), skin.textureUrl(), cape, skin.elytraTexture() == null ? cape : skin.elytraTexture(), skin.model(), skin.secure()));
	}
}
