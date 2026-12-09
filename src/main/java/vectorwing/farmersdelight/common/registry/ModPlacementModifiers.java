package vectorwing.farmersdelight.common.registry;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.world.filter.BiomeTagFilter;

public class ModPlacementModifiers
{
	public static final MapCodec<BiomeTagFilter> BIOME_TAG = Registry.register(BuiltInRegistries.PLACEMENT_MODIFIER_TYPE,
			Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "biome_tag"), BiomeTagFilter.CODEC);

	public static void init() {
	}
}
