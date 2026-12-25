package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.util.PlayerHeads;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
	@Inject(method = "isSameItemSameTags", at = @At("RETURN"), cancellable = true)
	private static void randompatches$stackPlayerHeads(ItemStack a, ItemStack b, CallbackInfoReturnable<Boolean> info) {
		if (!info.getReturnValue() && PlayerHeads.canStack(a, b)) info.setReturnValue(true);
	}
}
