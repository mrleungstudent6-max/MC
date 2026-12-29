package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(ItemBlockRenderTypes.class)
public abstract class ItemBlockRenderTypesMixin {
	@Unique
	private static boolean randompatches$translucent(BlockState state) {
		return state.is(Blocks.WATER_CAULDRON) && RandomPatches.config().clientBugFixes.fixWaterInCauldronsRenderingAsOpaque;
	}

	@Inject(method = "getChunkRenderType", at = @At("HEAD"), cancellable = true)
	private static void randompatches$cauldron(BlockState state, CallbackInfoReturnable<ChunkSectionLayer> info) {
		if (randompatches$translucent(state)) info.setReturnValue(ChunkSectionLayer.TRANSLUCENT);
	}

	//#if forge
	@Inject(method = "getRenderLayers", at = @At("HEAD"), cancellable = true)
	private static void randompatches$cauldronLayers(BlockState state, CallbackInfoReturnable<java.util.Collection<ChunkSectionLayer>> info) {
		if (randompatches$translucent(state)) info.setReturnValue(java.util.EnumSet.of(ChunkSectionLayer.TRANSLUCENT));
	}
	//#endif
}
