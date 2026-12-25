package com.therandomlabs.randompatches.mixin.client;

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

	/** Always the result of the normal method, which first looks up the collision shape. */
	@Override
	protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
		return 1;
	}
}
