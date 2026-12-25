package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
	@Inject(method = "hasFoil", at = @At("HEAD"), cancellable = true)
	private void randompatches$bookGlint(CallbackInfoReturnable<Boolean> info) {
		if (RandomPatches.config().client.removeGlowingEffectFromEnchantedBooks && ((ItemStack) (Object) this).is(Items.ENCHANTED_BOOK)) info.setReturnValue(false);
	}
}
