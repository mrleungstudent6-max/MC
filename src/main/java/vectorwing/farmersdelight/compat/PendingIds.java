package vectorwing.farmersdelight.compat;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.resources.ResourceKey;

/**
 * Since 1.21.2, Block/Item properties need their registry id before construction. Upstream builds properties inside
 * registration suppliers, so the registrar publishes the id being registered here and mixins stamp it onto new Properties.
 */
public final class PendingIds
{
	public static ResourceKey<Block> block;
	public static ResourceKey<Item> item;

	private PendingIds() {
	}
}
