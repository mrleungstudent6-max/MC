package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemBlockRenderTypes.class)
public abstract class ItemBlockRenderTypesMixin {
	@Inject(method = "getChunkRenderType", at = @At("HEAD"), cancellable = true)
	private static void randompatches$translucentCauldronWater(BlockState state, CallbackInfoReturnable<RenderType> info) {
		if (state.is(Blocks.WATER_CAULDRON) && RandomPatches.config().clientBugFixes.fixWaterInCauldronsRenderingAsOpaque) {
			info.setReturnValue(RenderType.translucent());
		}
	}

	//#if forge
	@Inject(method = "getRenderLayers", at = @At("HEAD"), cancellable = true, remap = false)
	private static void randompatches$translucentCauldronWaterForge(BlockState state, CallbackInfoReturnable<net.minecraftforge.client.ChunkRenderTypeSet> info) {
		if (state.is(Blocks.WATER_CAULDRON) && RandomPatches.config().clientBugFixes.fixWaterInCauldronsRenderingAsOpaque) {
			info.setReturnValue(net.minecraftforge.client.ChunkRenderTypeSet.of(RenderType.translucent()));
		}
	}
	//#endif
}
