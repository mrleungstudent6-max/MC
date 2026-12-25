package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.config.RPConfig.PlayerHeadStackingFixMode;
import com.therandomlabs.randompatches.util.PlayerHeads;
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
		if (info.getReturnValue() || !a.is(Items.PLAYER_HEAD) || !b.is(Items.PLAYER_HEAD)) return;
		PlayerHeadStackingFixMode mode = RandomPatches.config().miscBugFixes.fixPlayerHeadStacking;
		if (mode != PlayerHeadStackingFixMode.DISABLED && PlayerHeads.same(a, b, mode)) info.setReturnValue(true);
	}

	@Inject(method = "hasFoil", at = @At("HEAD"), cancellable = true)
	private void randompatches$noGlint(CallbackInfoReturnable<Boolean> info) {
		if (((ItemStack) (Object) this).is(Items.ENCHANTED_BOOK) && RandomPatches.config().client.removeGlowingEffectFromEnchantedBooks) info.setReturnValue(false);
	}
}
