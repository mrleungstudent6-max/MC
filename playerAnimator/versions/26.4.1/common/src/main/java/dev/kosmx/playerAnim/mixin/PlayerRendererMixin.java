package dev.kosmx.playerAnim.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.kosmx.playerAnim.api.PartKey;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode;
import dev.kosmx.playerAnim.core.util.Vec3f;
import dev.kosmx.playerAnim.impl.IAnimatedPlayer;
import dev.kosmx.playerAnim.impl.IPlayerAnimationState;
import dev.kosmx.playerAnim.impl.RenderCompat;
import dev.kosmx.playerAnim.impl.animation.AnimationApplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public abstract class PlayerRendererMixin {

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("HEAD"))
    private void modifyRenderState(Avatar avatar, AvatarRenderState renderState, float tickDelta, CallbackInfo ci) {
        IPlayerAnimationState state = (IPlayerAnimationState) renderState;
        // Mannequins use this renderer too, but only players can be animated
        AnimationApplier animation = avatar instanceof IAnimatedPlayer player ? player.playerAnimator_getAnimation() : AnimationApplier.EMPTY;
        if (animation != AnimationApplier.EMPTY) animation.setTickDelta(tickDelta);

        boolean isCameraEntity = avatar == Minecraft.getInstance().getCameraEntity();
        state.playerAnimator$setAnimationApplier(animation, tickDelta);
        state.playerAnimator$setLocalPlayer(avatar instanceof LocalPlayer);
        state.playerAnimator$setCameraEntity(isCameraEntity);
        state.playerAnimator$setFirstPersonPass(isCameraEntity && FirstPersonMode.isFirstPersonPass());
    }

    @Inject(method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V", at = @At("RETURN"))
    private void applyBodyTransforms(AvatarRenderState renderState, PoseStack matrixStack, float bodyRot, float entityScale, CallbackInfo ci) {
        var animationPlayer = ((IPlayerAnimationState) renderState).playerAnimator$getAnimationApplier();
        if (animationPlayer.isActive()) {

            //These are additive properties
            Vec3f scale = animationPlayer.get3DTransform(PartKey.BODY, TransformType.SCALE,
                    new Vec3f(ModelPart.DEFAULT_SCALE, ModelPart.DEFAULT_SCALE, ModelPart.DEFAULT_SCALE)
            );
            matrixStack.scale(scale.getX(), scale.getY(), scale.getZ());
            Vec3f pos = animationPlayer.get3DTransform(PartKey.BODY, TransformType.POSITION, Vec3f.ZERO);
            matrixStack.translate(pos.getX(), pos.getY() + 0.7, pos.getZ());
            Vec3f rot = animationPlayer.get3DTransform(PartKey.BODY, TransformType.ROTATION, Vec3f.ZERO);
            RenderCompat.rotate(matrixStack, Axis.ZP.rotation(rot.getZ()));    //roll
            RenderCompat.rotate(matrixStack, Axis.YP.rotation(rot.getY()));    //pitch
            RenderCompat.rotate(matrixStack, Axis.XP.rotation(rot.getX()));    //yaw
            matrixStack.translate(0, -0.7d, 0);
        }
    }

    /**
     * The vanilla first person hand does not pose the model, so a part hidden by the first person pass would stay hidden
     */
    @Inject(method = "submitHand", at = @At("HEAD"))
    private void showHand(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, Identifier skin, ModelPart arm, boolean hasSleeve, CallbackInfo ci) {
        arm.getAllParts().forEach(part -> part.skipDraw = false);
    }
}
