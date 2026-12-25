package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(BambooStalkBlock.class)
public abstract class BambooStalkBlockMixin extends Block {
	private BambooStalkBlockMixin(Properties properties) {
		super(properties);
	}

	/** The result is always 1, but vanilla compares shapes to find out. */
	@Override
	protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
		return RandomPatches.config().client.optimizeBambooRendering ? 1 : super.getShadeBrightness(state, level, pos);
	}
}
