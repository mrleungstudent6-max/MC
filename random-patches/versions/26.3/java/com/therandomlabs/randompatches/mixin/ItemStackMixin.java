package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.util.HeadStacking;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
	@Inject(method = "isSameItemSameComponents", at = @At("RETURN"), cancellable = true)
	private static void randompatches$stackHeads(ItemStack a, ItemStack b, CallbackInfoReturnable<Boolean> info) {
		if (!info.getReturnValue() && a.is(Items.PLAYER_HEAD) && b.is(Items.PLAYER_HEAD) && HeadStacking.canStack(a, b)) info.setReturnValue(true);
	}

	@Inject(method = "hasFoil", at = @At("HEAD"), cancellable = true)
	private void randompatches$noGlint(CallbackInfoReturnable<Boolean> info) {
		if (RandomPatches.config().client.removeGlowingEffectFromEnchantedBooks && ((ItemStack) (Object) this).is(Items.ENCHANTED_BOOK)) info.setReturnValue(false);
	}
}
