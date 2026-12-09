package vectorwing.farmersdelight.common.registry;

import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.biome.v1.data.BiomeModifiers;
import net.minecraft.resources.Identifier;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.world.modifier.AddFeaturesByFilterBiomeModifier;

/**
 * Biome modifiers are data-driven (data/farmersdelight/biome_modifier/*.json, registry fabric:biome_modifier).
 * Only the modifier TYPE needs registering in code.
 */
public class ModBiomeModifiers
{
	public static final MapCodec<AddFeaturesByFilterBiomeModifier> ADD_FEATURES_BY_FILTER = BiomeModifiers.registerType(
			Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "add_features_by_filter"), AddFeaturesByFilterBiomeModifier.CODEC);

	public static void init() {
	}
}
