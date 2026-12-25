package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantedBookItem.class)
public abstract class EnchantedBookItemMixin {
	@Inject(method = "isFoil", at = @At("HEAD"), cancellable = true)
	private void randompatches$noGlint(ItemStack stack, CallbackInfoReturnable<Boolean> info) {
		if (RandomPatches.config().client.removeGlowingEffectFromEnchantedBooks) info.setReturnValue(false);
	}
}
