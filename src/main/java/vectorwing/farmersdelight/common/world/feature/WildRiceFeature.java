package vectorwing.farmersdelight.common.world.feature;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import vectorwing.farmersdelight.common.block.WildRiceBlock;
import vectorwing.farmersdelight.common.registry.ModBlocks;

/** RandomPatchConfiguration no longer exists in 26.4; the three numbers it carried are fields of the feature. */
public record WildRiceFeature(int tries, int xzSpread, int ySpread) implements Feature
{
	public static final MapCodec<WildRiceFeature> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			ExtraCodecs.POSITIVE_INT.optionalFieldOf("tries", 128).forGetter(WildRiceFeature::tries),
			ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("xz_spread", 7).forGetter(WildRiceFeature::xzSpread),
			ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("y_spread", 3).forGetter(WildRiceFeature::ySpread)
	).apply(i, WildRiceFeature::new));

	@Override
	public MapCodec<WildRiceFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		BlockPos base = level.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR_WG, origin);
		int placed = 0;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

		for (int j = 0; j < this.tries; ++j) {
			pos.set(base).move(
					random.nextInt(this.xzSpread + 1) - random.nextInt(this.xzSpread + 1),
					random.nextInt(this.ySpread + 1) - random.nextInt(this.ySpread + 1),
					random.nextInt(this.xzSpread + 1) - random.nextInt(this.xzSpread + 1));

			if (level.getBlockState(pos).getBlock() == Blocks.WATER && level.getBlockState(pos.above()).getBlock() == Blocks.AIR) {
				BlockState bottomRiceState = ModBlocks.WILD_RICE.get().defaultBlockState().setValue(WildRiceBlock.HALF, DoubleBlockHalf.LOWER);
				if (bottomRiceState.canSurvive(level, pos)) {
					DoublePlantBlock.placeAt(level, bottomRiceState, pos, 2);
					++placed;
				}
			}
		}

		return placed > 0;
	}
}
