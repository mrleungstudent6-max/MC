package vectorwing.farmersdelight.client.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vectorwing.farmersdelight.common.registry.ModBlocks;

/**
 * Port of upstream {@code HideBlockBreakProgressMixin} (BlockRenderDispatcher#renderBreakingTexture): the block
 * breaking crack overlay is not drawn on canvas rugs. In 26.4 the overlays are collected into the level render state
 * during extraction, so the rug entries are simply dropped afterwards.
 */
@Mixin(LevelExtractor.class)
public abstract class HideBlockBreakProgressMixin
{
	@Inject(method = "extractBlockDestroyAnimation", at = @At("TAIL"))
	private void farmersdelight$hideCanvasRugBreakProgress(Camera camera, LevelRenderState levelRenderState, CallbackInfo ci) {
		levelRenderState.blockBreakingRenderStates.removeIf(state -> state.blockState().is(ModBlocks.CANVAS_RUG.get()));
	}
}
