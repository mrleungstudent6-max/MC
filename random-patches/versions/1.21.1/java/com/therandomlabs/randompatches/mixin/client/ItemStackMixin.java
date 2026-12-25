package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
	@Inject(method = "hasFoil", at = @At("HEAD"), cancellable = true)
	private void randompatches$enchantedBook(CallbackInfoReturnable<Boolean> info) {
		if (RandomPatches.config().client.removeGlowingEffectFromEnchantedBooks && ((ItemStack) (Object) this).is(Items.ENCHANTED_BOOK)) {
			info.setReturnValue(false);
		}
	}
}
