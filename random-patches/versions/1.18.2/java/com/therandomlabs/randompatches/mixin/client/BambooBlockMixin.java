package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BambooBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BambooBlock.class)
public abstract class BambooBlockMixin extends Block {
	private BambooBlockMixin(Properties properties) {
		super(properties);
	}

	/** The normal method computes the shape of the block, but the result is always 1 for bamboo. */
	@Override
	@SuppressWarnings("deprecation")
	public float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
		return RandomPatches.config().client.optimizeBambooRendering ? 1 : super.getShadeBrightness(state, level, pos);
	}
}
