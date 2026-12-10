package vectorwing.farmersdelight.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vectorwing.farmersdelight.common.item.SkilletItem;
import vectorwing.farmersdelight.common.registry.ModDataComponents;

/**
 * Port of the NeoForge {@code PROXY_SKILLET_FLIP} arm pose ({@code SkilletItemRenderer.ArmPoseTransformer}):
 * while a skillet is being used and a flip is in progress, the holding arm swings with the toss.
 * Kept as a mixin on NeoForge too (instead of an enum-extended ArmPose + IClientItemExtensions, which would need an
 * enumextensions.json): the vanilla pose (ITEM) is computed first and the
 * arm's pitch is then overridden.
 */
@Mixin(HumanoidModel.class)
public abstract class SkilletArmPoseMixin
{
	@Shadow
	@Final
	public ModelPart rightArm;

	@Shadow
	@Final
	public ModelPart leftArm;

	@Inject(method = "poseRightArm", at = @At("TAIL"))
	private void farmersdelight$poseRightArmSkillet(HumanoidRenderState state, CallbackInfo ci) {
		Float xRot = farmersdelight$skilletFlipArmPitch(state, HumanoidArm.RIGHT);
		if (xRot != null) {
			this.rightArm.xRot = xRot;
		}
	}

	@Inject(method = "poseLeftArm", at = @At("TAIL"))
	private void farmersdelight$poseLeftArmSkillet(HumanoidRenderState state, CallbackInfo ci) {
		Float xRot = farmersdelight$skilletFlipArmPitch(state, HumanoidArm.LEFT);
		if (xRot != null) {
			this.leftArm.xRot = xRot;
		}
	}

	private static Float farmersdelight$skilletFlipArmPitch(HumanoidRenderState state, HumanoidArm arm) {
		if (!state.isUsingItem || state.useItemHand.asArm(state.mainArm) != arm) {
			return null;
		}
		ItemStack stack = state.getUseItemStackForArm(arm);
		if (!(stack.getItem() instanceof SkilletItem)) {
			return null;
		}
		Long timestamp = stack.get(ModDataComponents.SKILLET_FLIP_TIMESTAMP.get());
		Minecraft mc = Minecraft.getInstance();
		if (timestamp == null || mc.level == null) {
			return null;
		}
		float partialTicks = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		float animation = Math.clamp(((mc.level.getGameTime() - timestamp) + partialTicks) / SkilletItem.FLIP_TIME, 0.0F, 1.0F);
		return (-Mth.sin(animation * Mth.TWO_PI) * 15.0F - 20.0F) * Mth.DEG_TO_RAD;
	}
}
