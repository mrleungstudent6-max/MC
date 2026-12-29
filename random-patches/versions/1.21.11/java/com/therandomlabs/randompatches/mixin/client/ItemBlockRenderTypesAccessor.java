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

	//#if forge
	/** Forge reads its own copy of the map. */
	@Accessor(value = "BLOCK_RENDER_TYPES", remap = false)
	static Map<net.minecraft.core.Holder.Reference<Block>, java.util.Collection<ChunkSectionLayer>> randompatches$forgeLayers() {
		throw new AssertionError();
	}
	//#endif
}
