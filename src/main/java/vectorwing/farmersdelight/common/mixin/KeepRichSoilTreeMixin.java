package vectorwing.farmersdelight.common.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vectorwing.farmersdelight.common.registry.ModBlocks;

import java.util.function.BiConsumer;

/** Stops trees (including giant spruces) from replacing the Rich Soil below their trunk with dirt/podzol. */
@Mixin(TrunkPlacer.class)
public abstract class KeepRichSoilTreeMixin
{
	@Inject(at = @At("HEAD"), method = "placeBelowTrunkBlock", cancellable = true)
	private static void farmersdelight$keepRichSoil(WorldGenLevel level, BiConsumer<BlockPos, BlockState> trunkSetter, RandomSource random, BlockPos pos, TreeFeature tree, CallbackInfo ci) {
		if (level.isStateAtPosition(pos, state -> state.is(ModBlocks.RICH_SOIL.get()))) {
			ci.cancel();
		}
	}
}
