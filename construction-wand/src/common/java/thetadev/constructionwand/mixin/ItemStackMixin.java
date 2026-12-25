package thetadev.constructionwand.mixin;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import thetadev.constructionwand.items.wand.ItemWandBasic;

/** Makes the durability set in the config effective */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin
{
    @Shadow
    public abstract Item getItem();

    @Inject(method = "getMaxDamage", at = @At("HEAD"), cancellable = true)
    private void constructionwand$getMaxDamage(CallbackInfoReturnable<Integer> cir) {
        if(getItem() instanceof ItemWandBasic wand) cir.setReturnValue(wand.getConfiguredDurability());
    }
}
