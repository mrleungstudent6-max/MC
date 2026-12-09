package vectorwing.farmersdelight.common.registry;

import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import vectorwing.farmersdelight.common.utility.RecipeUtils;
import vectorwing.farmersdelight.common.world.modifier.AddFeaturesByFilterBiomeModifier;

/** Biome modifiers are data-driven (data/farmersdelight/neoforge/biome_modifier/*.json); only the TYPE is registered here. */
public class ModBiomeModifiers
{
	public static void register(RegisterEvent event) {
		event.register(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, helper ->
				helper.register(RecipeUtils.FDLocation("add_features_by_filter"), AddFeaturesByFilterBiomeModifier.CODEC));
	}
}
