package vectorwing.farmersdelight.common.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import vectorwing.farmersdelight.FarmersDelight;

public class ModMaterials
{
	/** Repair items for flint tools. Defined in data/farmersdelight/tags/item/flint_tool_materials.json */
	public static final TagKey<Item> FLINT_TOOL_MATERIALS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "flint_tool_materials"));

	public static final ToolMaterial FLINT = new ToolMaterial(BlockTags.INCORRECT_FOR_WOODEN_TOOL, 131, 4.0F, 1.0F, 5, FLINT_TOOL_MATERIALS);
}
