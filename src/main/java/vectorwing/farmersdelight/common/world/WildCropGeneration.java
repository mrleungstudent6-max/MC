package vectorwing.farmersdelight.common.world;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import vectorwing.farmersdelight.FarmersDelight;

/**
 * Resource keys for the wild crop features. The features themselves are JSON
 * (data/farmersdelight/worldgen/feature and placed_feature); datagen bootstrap code was dropped in the Fabric port.
 * Note: in 26.4 the "configured feature" registry is Registries.FEATURE (worldgen/feature).
 */
public class WildCropGeneration
{
	public static ResourceKey<Feature> FEATURE_PATCH_SANDY_SHRUB = feature("patch_sandy_shrub");
	public static ResourceKey<Feature> FEATURE_PATCH_WILD_CABBAGES = feature("patch_wild_cabbages");
	public static ResourceKey<Feature> FEATURE_PATCH_WILD_ONIONS = feature("patch_wild_onions");
	public static ResourceKey<Feature> FEATURE_PATCH_WILD_TOMATOES = feature("patch_wild_tomatoes");
	public static ResourceKey<Feature> FEATURE_PATCH_WILD_CARROTS = feature("patch_wild_carrots");
	public static ResourceKey<Feature> FEATURE_PATCH_WILD_POTATOES = feature("patch_wild_potatoes");
	public static ResourceKey<Feature> FEATURE_PATCH_WILD_BEETROOTS = feature("patch_wild_beetroots");
	public static ResourceKey<Feature> FEATURE_PATCH_WILD_RICE = feature("patch_wild_rice");
	public static ResourceKey<Feature> FEATURE_PATCH_BROWN_MUSHROOM_COLONIES = feature("patch_brown_mushroom_colony");
	public static ResourceKey<Feature> FEATURE_PATCH_RED_MUSHROOM_COLONIES = feature("patch_red_mushroom_colony");

	public static ResourceKey<PlacedFeature> PATCH_WILD_CABBAGES = placed("patch_wild_cabbages");
	public static ResourceKey<PlacedFeature> PATCH_WILD_ONIONS = placed("patch_wild_onions");
	public static ResourceKey<PlacedFeature> PATCH_WILD_TOMATOES = placed("patch_wild_tomatoes");
	public static ResourceKey<PlacedFeature> PATCH_WILD_CARROTS = placed("patch_wild_carrots");
	public static ResourceKey<PlacedFeature> PATCH_WILD_POTATOES = placed("patch_wild_potatoes");
	public static ResourceKey<PlacedFeature> PATCH_WILD_BEETROOTS = placed("patch_wild_beetroots");
	public static ResourceKey<PlacedFeature> PATCH_WILD_RICE = placed("patch_wild_rice");
	public static ResourceKey<PlacedFeature> PATCH_BROWN_MUSHROOM_COLONIES = placed("patch_brown_mushroom_colony");
	public static ResourceKey<PlacedFeature> PATCH_RED_MUSHROOM_COLONIES = placed("patch_red_mushroom_colony");

	private static ResourceKey<Feature> feature(String name) {
		return ResourceKey.create(Registries.FEATURE, Identifier.fromNamespaceAndPath(FarmersDelight.MODID, name));
	}

	private static ResourceKey<PlacedFeature> placed(String name) {
		return ResourceKey.create(Registries.PLACED_FEATURE, Identifier.fromNamespaceAndPath(FarmersDelight.MODID, name));
	}
}
