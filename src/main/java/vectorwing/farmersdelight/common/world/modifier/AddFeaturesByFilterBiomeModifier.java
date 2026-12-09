package vectorwing.farmersdelight.common.world.modifier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.biome.v1.BiomeModificationContext;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.fabricmc.fabric.api.biome.v1.data.BiomeModifier;
import net.minecraft.core.HolderSet;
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
	public ModificationPhase getPhase() {
		return ModificationPhase.ADDITIONS;
	}

	@Override
	public boolean matches(BiomeSelectionContext context) {
		if (!this.allowedBiomes.contains(context.getBiomeHolder())) return false;
		if (this.deniedBiomes.isPresent() && this.deniedBiomes.get().contains(context.getBiomeHolder())) return false;
		float temperature = context.getBiome().getBaseTemperature();
		if (this.minimumTemperature.isPresent() && temperature < this.minimumTemperature.get()) return false;
		return this.maximumTemperature.isEmpty() || !(temperature > this.maximumTemperature.get());
	}

	@Override
	public void modify(BiomeSelectionContext selection, BiomeModificationContext context) {
		this.features.forEach(holder -> holder.unwrapKey()
				.ifPresent(key -> context.getGenerationSettings().addFeature(this.step, key)));
	}
}
