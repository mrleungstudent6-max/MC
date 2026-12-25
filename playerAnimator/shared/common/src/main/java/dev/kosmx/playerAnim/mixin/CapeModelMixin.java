package dev.kosmx.playerAnim.mixin;

import dev.kosmx.playerAnim.api.PartKey;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.core.util.Vec3f;
import dev.kosmx.playerAnim.impl.IPlayerAnimationState;
import dev.kosmx.playerAnim.impl.animation.AnimationApplier;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerCapeModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The cape is a child of the torso and that one is already animated in {@link PlayerModelMixin},
 * only the cape's own transformation is needed here.
 */
@Mixin(PlayerCapeModel.class)
public class CapeModelMixin {
    @Shadow @Final private ModelPart cape;

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("RETURN"))
    private void animateCape(AvatarRenderState renderState, CallbackInfo ci) {
        AnimationApplier emote = ((IPlayerAnimationState) renderState).playerAnimator$getAnimationApplier();
        if (emote.isActive()) {
            Vec3f pos = emote.get3DTransform(PartKey.CAPE, TransformType.POSITION, Vec3f.ZERO);
            Vec3f rot = emote.get3DTransform(PartKey.CAPE, TransformType.ROTATION, Vec3f.ZERO);
            Vec3f scale = emote.get3DTransform(PartKey.CAPE, TransformType.SCALE, Vec3f.ONE);

            // Replaces the vanilla movement. The initial pose is turned by 180 degrees, the animation is relative to that
            cape.resetPose();
            cape.x -= pos.getX();
            cape.y += pos.getY();
            cape.z -= pos.getZ();
            cape.rotateBy(new Quaternionf().rotationZYX(rot.getZ(), rot.getY(), rot.getX()));
            cape.xScale = scale.getX();
            cape.yScale = scale.getY();
            cape.zScale = scale.getZ();
        }
    }
}
