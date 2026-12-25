package dev.kosmx.playerAnim.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.kosmx.playerAnim.api.PartKey;
import dev.kosmx.playerAnim.impl.IPlayerAnimationState;
import dev.kosmx.playerAnim.impl.animation.AnimationApplier;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandLayer.class)
public class HeldItemMixin {

    @Inject(method = "submitArmWithItem", at = @At("HEAD"), cancellable = true)
    private void hideFirstPersonItem(ArmedEntityRenderState renderState, ItemStackRenderState item, ItemStack itemStack, HumanoidArm arm, PoseStack matrices, SubmitNodeCollector collector, int light, CallbackInfo ci) {
        if (renderState instanceof IPlayerAnimationState state && state.playerAnimator$isFirstPersonPass()) {
            var config = state.playerAnimator$getAnimationApplier().getFirstPersonConfiguration();
            if (!(arm == HumanoidArm.LEFT ? config.isShowLeftItem() : config.isShowRightItem())) {
                ci.cancel();
            }
        }
    }

    @Inject(method = "submitArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"))
    private void changeItemLocation(ArmedEntityRenderState renderState, ItemStackRenderState item, ItemStack itemStack, HumanoidArm arm, PoseStack matrices, SubmitNodeCollector collector, int light, CallbackInfo ci) {
        if (renderState instanceof IPlayerAnimationState state) {
            AnimationApplier animation = state.playerAnimator$getAnimationApplier();
            if (animation.isActive()) {
                animation.transformItem(arm == HumanoidArm.LEFT ? PartKey.LEFT_ITEM : PartKey.RIGHT_ITEM, matrices);
            }
        }
    }
}
