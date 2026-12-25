package dev.kosmx.playerAnim.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode;
import dev.kosmx.playerAnim.impl.IPlayerAnimationState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.PlayerItemInHandLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = LivingEntityRenderer.class, priority = 2000)
public class LivingEntityRendererMixin {
    @Shadow
    @Final
    protected List<Object> layers;

    private static final String SUBMIT = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V";

    @Inject(method = SUBMIT, at = @At("HEAD"))
    private void startFirstPersonPass(LivingEntityRenderState renderState, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
        if (renderState instanceof IPlayerAnimationState state) {
            FirstPersonMode.setFirstPersonPass(state.playerAnimator$isFirstPersonPass());
        }
    }

    @Inject(method = SUBMIT, at = @At("RETURN"))
    private void endFirstPersonPass(LivingEntityRenderState renderState, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
        if (renderState instanceof IPlayerAnimationState) {
            FirstPersonMode.setFirstPersonPass(false);
        }
    }

    @Redirect(method = SUBMIT, at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;layers:Ljava/util/List;", opcode = Opcodes.GETFIELD))
    private List<Object> filterLayers(LivingEntityRenderer<?, ?, ?> instance, LivingEntityRenderState renderState, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (renderState instanceof IPlayerAnimationState state && state.playerAnimator$isFirstPersonPass()) {
            boolean showArmor = state.playerAnimator$getAnimationApplier().getFirstPersonConfiguration().isShowArmor();
            return layers.stream().filter(layer -> layer instanceof PlayerItemInHandLayer || showArmor && layer instanceof HumanoidArmorLayer).toList();
        } else return layers;
    }
}
