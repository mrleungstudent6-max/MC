package vectorwing.farmersdelight.common.world.modifier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryAccess;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.Optional;

/** Data-driven biome modifier (data/&lt;ns&gt;/biome_modifier/*.json, type farmersdelight:add_features_by_filter). */
public record AddFeaturesByFilterBiomeModifier(
		HolderSet<Biome> allowedBiomes,
		Optional<HolderSet<Biome>> deniedBiomes,
		Optional<Float> minimumTemperature,
		Optional<Float> maximumTemperature,
		HolderSet<PlacedFeature> features,
		GenerationStep.Decoration step
) implements BiomeModifier
{
	public static final MapCodec<AddFeaturesByFilterBiomeModifier> CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
			Biome.LIST_CODEC.fieldOf("allowed_biomes").forGetter(AddFeaturesByFilterBiomeModifier::allowedBiomes),
			Biome.LIST_CODEC.optionalFieldOf("denied_biomes").forGetter(AddFeaturesByFilterBiomeModifier::deniedBiomes),
			Codec.FLOAT.optionalFieldOf("min_temperature").forGetter(AddFeaturesByFilterBiomeModifier::minimumTemperature),
			Codec.FLOAT.optionalFieldOf("max_temperature").forGetter(AddFeaturesByFilterBiomeModifier::maximumTemperature),
			PlacedFeature.LIST_CODEC.fieldOf("features").forGetter(AddFeaturesByFilterBiomeModifier::features),
			GenerationStep.Decoration.CODEC.fieldOf("step").forGetter(AddFeaturesByFilterBiomeModifier::step)
	).apply(builder, AddFeaturesByFilterBiomeModifier::new));

	@Override
	public MapCodec<? extends BiomeModifier> codec() {
		return CODEC;
	}

	@Override
	public void modify(RegistryAccess registries, Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
		if (phase != Phase.ADD) return;
		if (!this.allowedBiomes.contains(biome)) return;
		if (this.deniedBiomes.isPresent() && this.deniedBiomes.get().contains(biome)) return;
		float temperature = biome.value().getBaseTemperature();
		if (this.minimumTemperature.isPresent() && temperature < this.minimumTemperature.get()) return;
		if (this.maximumTemperature.isPresent() && temperature > this.maximumTemperature.get()) return;
		this.features.forEach(holder -> builder.getGenerationSettings().addFeature(this.step, holder));
	}
}
