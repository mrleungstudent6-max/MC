package vectorwing.farmersdelight.common.registry;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.feature.Feature;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.world.feature.WildCropFeature;
import vectorwing.farmersdelight.common.world.feature.WildRiceFeature;

/** Registers the feature TYPES (codecs) in BuiltInRegistries.FEATURE_TYPE. Class-load (or init()) performs registration. */
public class ModBiomeFeatures
{
	public static final MapCodec<WildRiceFeature> WILD_RICE = register("wild_rice", WildRiceFeature.CODEC);
	public static final MapCodec<WildCropFeature> WILD_CROP = register("wild_crop", WildCropFeature.CODEC);

	private static <T extends Feature> MapCodec<T> register(String name, MapCodec<T> codec) {
		return Registry.register(BuiltInRegistries.FEATURE_TYPE, Identifier.fromNamespaceAndPath(FarmersDelight.MODID, name), codec);
	}

	public static void init() {
	}
}
