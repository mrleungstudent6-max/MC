package vectorwing.farmersdelight.common.world.feature;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.Optional;

/** In 26.4 a Feature is a self-contained record (the old FeatureConfiguration fields live in the feature itself). */
public record WildCropFeature(int tries, int xzSpread, int ySpread, Holder<PlacedFeature> primaryFeature,
							  Holder<PlacedFeature> secondaryFeature, Optional<Holder<PlacedFeature>> floorFeature) implements Feature
{
	public static final MapCodec<WildCropFeature> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			ExtraCodecs.POSITIVE_INT.optionalFieldOf("tries", 64).forGetter(WildCropFeature::tries),
			ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("xz_spread", 4).forGetter(WildCropFeature::xzSpread),
			ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("y_spread", 3).forGetter(WildCropFeature::ySpread),
			PlacedFeature.CODEC.fieldOf("primary_feature").forGetter(WildCropFeature::primaryFeature),
			PlacedFeature.CODEC.fieldOf("secondary_feature").forGetter(WildCropFeature::secondaryFeature),
			PlacedFeature.CODEC.optionalFieldOf("floor_feature").forGetter(WildCropFeature::floorFeature)
	).apply(i, WildCropFeature::new));

	@Override
	public MapCodec<WildCropFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		int placed = 0;
		int xz = this.xzSpread + 1;
		int y = this.ySpread + 1;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

		if (this.floorFeature.isPresent()) {
			for (int j = 0; j < this.tries; ++j) {
				pos.setWithOffset(origin, random.nextInt(xz) - random.nextInt(xz), random.nextInt(y) - random.nextInt(y), random.nextInt(xz) - random.nextInt(xz));
				if (this.floorFeature.get().value().place(level, generator, random, pos)) ++placed;
			}
		}

		for (int k = 0; k < this.tries; ++k) {
			int shorterXZ = xz - 2;
			pos.setWithOffset(origin, random.nextInt(shorterXZ) - random.nextInt(shorterXZ), random.nextInt(y) - random.nextInt(y), random.nextInt(shorterXZ) - random.nextInt(shorterXZ));
			if (this.primaryFeature.value().place(level, generator, random, pos)) ++placed;
		}

		for (int l = 0; l < this.tries; ++l) {
			pos.setWithOffset(origin, random.nextInt(xz) - random.nextInt(xz), random.nextInt(y) - random.nextInt(y), random.nextInt(xz) - random.nextInt(xz));
			if (this.secondaryFeature.value().place(level, generator, random, pos)) ++placed;
		}

		return placed > 0;
	}
}
