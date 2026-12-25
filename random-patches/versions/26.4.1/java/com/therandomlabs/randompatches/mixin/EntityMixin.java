package com.therandomlabs.randompatches.mixin;

import com.mojang.serialization.Codec;
import com.therandomlabs.randompatches.RandomPatches;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {
	@Unique private static final Codec<List<Double>> RANDOMPATCHES$BOX = Codec.DOUBLE.listOf(6, 6);

	@Shadow public abstract AABB getBoundingBox();

	@Shadow public abstract void setBoundingBox(AABB box);

	@Shadow public abstract Level level();

	@Shadow public abstract BlockPos blockPosition();

	@Inject(method = "isInWaterOrRain", at = @At("HEAD"), cancellable = true)
	private void randompatches$wetInCauldron(CallbackInfoReturnable<Boolean> info) {
		if (RandomPatches.config().miscBugFixes.fixEntitiesNotBeingConsideredWetInCauldrons
				&& level().getBlockState(blockPosition()).is(Blocks.WATER_CAULDRON)) info.setReturnValue(true);
	}

	/**
	 * MC-2025: rounding can make the bounding box smaller than it should be. After saving and loading it is calculated again
	 * and may then be inside a wall, so the exact box is saved. See https://redd.it/8pgd4q
	 */
	@Inject(method = "saveWithoutId", at = @At("TAIL"))
	private void randompatches$saveBox(ValueOutput output, CallbackInfo info) {
		if (!RandomPatches.config().miscBugFixes.fixMC2025) return;
		AABB box = getBoundingBox();
		output.store("BoundingBox", RANDOMPATCHES$BOX, List.of(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ));
	}

	@Inject(method = "load", at = @At("TAIL"))
	private void randompatches$loadBox(ValueInput input, CallbackInfo info) {
		if (!RandomPatches.config().miscBugFixes.fixMC2025) return;
		input.read("BoundingBox", RANDOMPATCHES$BOX).ifPresent(list -> {
			AABB saved = new AABB(list.get(0), list.get(1), list.get(2), list.get(3), list.get(4), list.get(5)), box = getBoundingBox();
			// Only undo rounding; copied data (commands, structures) may belong to another position
			if (randompatches$near(saved.minX, box.minX) && randompatches$near(saved.minY, box.minY) && randompatches$near(saved.minZ, box.minZ)
					&& randompatches$near(saved.maxX, box.maxX) && randompatches$near(saved.maxY, box.maxY) && randompatches$near(saved.maxZ, box.maxZ)) setBoundingBox(saved);
		});
	}

	@Unique
	private static boolean randompatches$near(double a, double b) {
		return Math.abs(a - b) < 1E-3;
	}
}
