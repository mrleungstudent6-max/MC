package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BambooStalkBlock.class)
public abstract class BambooStalkBlockMixin extends Block {
	private BambooStalkBlockMixin(Properties properties) {
		super(properties);
	}

	/** Bamboo is never a full block, so the result is always 1, but vanilla calculates the collision shape for it. */
	@Override
	protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
		return RandomPatches.config().client.optimizeBambooRendering ? 1 : super.getShadeBrightness(state, level, pos);
	}
}
