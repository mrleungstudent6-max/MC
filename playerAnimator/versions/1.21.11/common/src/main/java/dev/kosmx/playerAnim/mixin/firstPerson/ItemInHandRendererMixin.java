package dev.kosmx.playerAnim.mixin.firstPerson;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.kosmx.playerAnim.api.PartKey;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode;
import dev.kosmx.playerAnim.impl.IAnimatedPlayer;
import dev.kosmx.playerAnim.impl.animation.AnimationApplier;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla first person hands. {@link FirstPersonMode#THIRD_PERSON_MODEL} replaces them with the player model.
 */
@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {
    @Inject(method = "renderHandsWithItems", at = @At("HEAD"), cancellable = true)
    private void disableDefaultItemIfNeeded(float tickDelta, PoseStack poseStack, SubmitNodeCollector collector, LocalPlayer localPlayer, int light, CallbackInfo ci) {
        if (((IAnimatedPlayer) localPlayer).playerAnimator_getAnimation().getFirstPersonMode() == FirstPersonMode.THIRD_PERSON_MODEL) {
            ci.cancel();
        }
    }

    @Inject(method = "renderItem", at = @At("HEAD"))
    private void changeItemLocation(LivingEntity livingEntity, ItemStack itemStack, ItemDisplayContext context, PoseStack poseStack, SubmitNodeCollector collector, int light, CallbackInfo ci) {
        if (livingEntity instanceof IAnimatedPlayer player) {
            AnimationApplier animation = player.playerAnimator_getAnimation();
            if (animation.isActive() && !animation.isFirstPersonAnimationDisabled()) {
                animation.transformItem(context.leftHand() ? PartKey.LEFT_ITEM : PartKey.RIGHT_ITEM, poseStack);
            }
        }
    }
}
