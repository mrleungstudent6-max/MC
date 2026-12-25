package thetadev.constructionwand.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LevelRenderer;
//#if MC >= 260200
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
//#endif
//#if MC >= 260100
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
//#elseif MC >= 12109
import net.minecraft.client.renderer.state.BlockOutlineRenderState;
//#endif
//#if MC >= 12109 && MC < 260200
import net.minecraft.client.renderer.ShapeRenderer;
//#endif
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import thetadev.constructionwand.client.RenderBlockPreview;

/** Replaces the outline of the targeted block with the wand preview */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin
{
    //#if MC >= 260200
    @Inject(method = "submitHitOutline", at = @At("HEAD"), cancellable = true)
    private void constructionwand$preview(PoseStack poseStack, SubmitNodeCollector collector, RenderType renderType,
                                          BlockOutlineRenderState state, int color, float width, boolean afterTerrain, CallbackInfo ci) {
        RenderBlockPreview.Preview preview = RenderBlockPreview.get();
        if(preview == null) return;

        // The pose is relative to the targeted block
        BlockPos origin = state.pos();
        for(BlockPos pos : preview.blocks()) {
            poseStack.pushPose();
            poseStack.translate(pos.getX() - origin.getX(), pos.getY() - origin.getY(), pos.getZ() - origin.getZ());
            collector.submitShapeOutline(poseStack, Shapes.block(), renderType, preview.color(), width, afterTerrain);
            poseStack.popPose();
        }
        ci.cancel();
    }
    //#elseif MC >= 12109
    @Inject(method = "renderHitOutline", at = @At("HEAD"), cancellable = true)
    private void constructionwand$preview(PoseStack poseStack, VertexConsumer builder, double camX, double camY, double camZ,
                                          BlockOutlineRenderState state, int color, float width, CallbackInfo ci) {
        RenderBlockPreview.Preview preview = RenderBlockPreview.get();
        if(preview == null) return;

        for(BlockPos pos : preview.blocks()) {
            ShapeRenderer.renderShape(poseStack, builder, Shapes.block(),
                    pos.getX() - camX, pos.getY() - camY, pos.getZ() - camZ, preview.color(), width);
        }
        ci.cancel();
    }
    //#else
    @Inject(method = "renderHitOutline", at = @At("HEAD"), cancellable = true)
    private void constructionwand$preview(PoseStack poseStack, VertexConsumer builder, Entity entity, double camX, double camY, double camZ,
                                          BlockPos target, BlockState state, CallbackInfo ci) {
        RenderBlockPreview.Preview preview = RenderBlockPreview.get();
        if(preview == null) return;

        int c = preview.color();
        for(BlockPos pos : preview.blocks()) {
            LevelRenderer.renderLineBox(poseStack, builder, new AABB(pos).move(-camX, -camY, -camZ),
                    (c >> 16 & 255) / 255F, (c >> 8 & 255) / 255F, (c & 255) / 255F, (c >>> 24) / 255F);
        }
        ci.cancel();
    }
    //#endif
}
