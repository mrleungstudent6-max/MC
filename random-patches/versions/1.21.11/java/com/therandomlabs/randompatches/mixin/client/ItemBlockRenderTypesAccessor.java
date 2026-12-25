package com.therandomlabs.randompatches.mixin.client;

import java.util.Map;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ItemBlockRenderTypes.class)
public interface ItemBlockRenderTypesAccessor {
	@Accessor("TYPE_BY_BLOCK")
	static Map<Block, ChunkSectionLayer> randompatches$layers() {
		throw new AssertionError();
	}
}
