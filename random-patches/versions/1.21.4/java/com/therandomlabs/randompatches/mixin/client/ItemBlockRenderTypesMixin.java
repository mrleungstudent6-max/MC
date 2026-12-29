package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(ItemBlockRenderTypes.class)
public abstract class ItemBlockRenderTypesMixin {
	@Unique
	private static boolean randompatches$translucent(BlockState state) {
		return state.is(Blocks.WATER_CAULDRON) && RandomPatches.config().clientBugFixes.fixWaterInCauldronsRenderingAsOpaque;
	}

	@Inject(method = "getChunkRenderType", at = @At("HEAD"), cancellable = true)
	private static void randompatches$cauldron(BlockState state, CallbackInfoReturnable<RenderType> info) {
		if (randompatches$translucent(state)) info.setReturnValue(RenderType.translucent());
	}

	//#if neoforge
	@Inject(method = "getRenderLayers", at = @At("HEAD"), cancellable = true)
	private static void randompatches$cauldronLayers(BlockState state, CallbackInfoReturnable<net.neoforged.neoforge.client.ChunkRenderTypeSet> info) {
		if (randompatches$translucent(state)) info.setReturnValue(net.neoforged.neoforge.client.ChunkRenderTypeSet.of(RenderType.translucent()));
	}
	//#elif forge
	@Inject(method = "getRenderLayers", at = @At("HEAD"), cancellable = true)
	private static void randompatches$cauldronLayers(BlockState state, CallbackInfoReturnable<net.minecraftforge.client.ChunkRenderTypeSet> info) {
		if (randompatches$translucent(state)) info.setReturnValue(net.minecraftforge.client.ChunkRenderTypeSet.of(RenderType.translucent()));
	}
	//#endif
}
