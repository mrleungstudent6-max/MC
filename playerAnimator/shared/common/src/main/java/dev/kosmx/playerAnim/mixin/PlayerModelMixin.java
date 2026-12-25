package dev.kosmx.playerAnim.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.kosmx.playerAnim.api.PartKey;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode;
import dev.kosmx.playerAnim.impl.IMutableModel;
import dev.kosmx.playerAnim.impl.IPlayerAnimationState;
import dev.kosmx.playerAnim.impl.RenderCompat;
import dev.kosmx.playerAnim.impl.IPlayerModel;
import dev.kosmx.playerAnim.impl.animation.AnimationApplier;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * This model is used for the body, the armor and (as a subclass) the cape, all of them are posed here.
 */
@Mixin(value = PlayerModel.class, priority = 2000)//Apply after NotEnoughAnimation's inject
public abstract class PlayerModelMixin extends HumanoidModel<AvatarRenderState> implements IPlayerModel {
    @Shadow @Final public ModelPart rightSleeve;
    @Shadow @Final public ModelPart leftSleeve;

    @Unique
    private boolean playerAnimator$firstPersonNext = false;

    private PlayerModelMixin(ModelPart modelPart) {
        super(modelPart);
    }

    // Vanilla resets every part to its initial pose before this
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("RETURN"))
    private void setupPlayerAnimation(AvatarRenderState renderState, CallbackInfo ci) {
        IPlayerAnimationState state = (IPlayerAnimationState) renderState;
        AnimationApplier emote = state.playerAnimator$getAnimationApplier();

        // The model may be posed long after the entity was submitted, restore the pass for the animations
        boolean previousPass = FirstPersonMode.isFirstPersonPass();
        FirstPersonMode.setFirstPersonPass(state.playerAnimator$isFirstPersonPass());
        try {
            if (!playerAnimator$firstPersonNext && emote.isActive()) {
                ((IMutableModel) this).playerAnimator$setAnimation(emote);

                emote.updatePart(PartKey.HEAD, this.head);
                emote.updatePart(PartKey.RIGHT_ARM, this.rightArm);
                emote.updatePart(PartKey.LEFT_ARM, this.leftArm);
                emote.updatePart(PartKey.RIGHT_LEG, this.rightLeg);
                emote.updatePart(PartKey.LEFT_LEG, this.leftLeg);
                emote.updatePart(PartKey.TORSO, this.body);
            } else {
                playerAnimator$firstPersonNext = false;
                ((IMutableModel) this).playerAnimator$setAnimation(AnimationApplier.EMPTY);
            }

            if (state.playerAnimator$isFirstPersonPass()) {
                var config = emote.getFirstPersonConfiguration();
                // Hiding all parts, because they should not be visible in first person
                playerAnimator$setSkipDraw(true);
                // Showing arms based on configuration
                this.rightArm.skipDraw = this.rightSleeve.skipDraw = !config.isShowRightArm();
                this.leftArm.skipDraw = this.leftSleeve.skipDraw = !config.isShowLeftArm();
            } else {
                playerAnimator$setSkipDraw(false);
            }
        } finally {
            FirstPersonMode.setFirstPersonPass(previousPass);
        }
    }

    @WrapWithCondition(method = "translateToHand(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lnet/minecraft/world/entity/HumanoidArm;Lcom/mojang/blaze3d/vertex/PoseStack;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/geom/ModelPart;translateAndRotate(Lcom/mojang/blaze3d/vertex/PoseStack;)V"))
    private boolean translateToHand(ModelPart modelPart, PoseStack poseStack) {
        if (((IMutableModel) this).playerAnimator$getAnimation().isActive()) {
            // Do not scale the item with the arm, only move it to the end of the scaled arm
            poseStack.translate(modelPart.x / 16.0F, modelPart.y / 16.0F, modelPart.z / 16.0F);
            if (modelPart.xRot != 0.0F || modelPart.yRot != 0.0F || modelPart.zRot != 0.0F) {
                RenderCompat.rotate(poseStack, new Quaternionf().rotationZYX(modelPart.zRot, modelPart.yRot, modelPart.xRot));
            }
            poseStack.translate(0, (modelPart.yScale - 1) * 0.609375, (modelPart.zScale - 1) * 0.0625);

            return false;
        }
        return true;
    }

    @Unique
    private void playerAnimator$setSkipDraw(boolean skip) {
        // Not using ModelPart#visible: other mods and shaders use that one
        for (ModelPart part : this.allParts()) {
            part.skipDraw = skip;
        }
    }

    /**
     * @author KosmX - Player Animator library
     */
    @Override
    public void playerAnimator_prepForFirstPersonRender() {
        playerAnimator$firstPersonNext = true;
    }
}
