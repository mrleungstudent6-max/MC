package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {
	@Unique private static final Codec<List<Double>> randompatches$DOUBLES = Codec.DOUBLE.listOf();

	@Shadow public abstract AABB getBoundingBox();
	@Shadow public abstract void setBoundingBox(AABB box);
	@Shadow public abstract Level level();
	@Shadow public abstract BlockPos blockPosition();

	@Inject(method = "isInWaterOrRain", at = @At("RETURN"), cancellable = true)
	private void randompatches$wetInCauldron(CallbackInfoReturnable<Boolean> info) {
		if (!info.getReturnValue() && RandomPatches.config().miscBugFixes.fixEntitiesNotBeingConsideredWetInCauldrons
				&& level().getBlockState(blockPosition()).is(Blocks.WATER_CAULDRON)) info.setReturnValue(true);
	}

	/** MC-2025: a recomputed bounding box can be a tiny bit different and get stuck in a wall. */
	@Inject(method = "saveWithoutId", at = @At("TAIL"))
	private void randompatches$saveBox(ValueOutput output, CallbackInfo info) {
		if (!RandomPatches.config().miscBugFixes.fixMC2025) return;
		AABB box = getBoundingBox();
		output.store("BoundingBox", randompatches$DOUBLES, List.of(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ));
	}

	@Inject(method = "load", at = @At("TAIL"))
	private void randompatches$loadBox(ValueInput input, CallbackInfo info) {
		if (!RandomPatches.config().miscBugFixes.fixMC2025) return;
		List<Double> values = input.read("BoundingBox", randompatches$DOUBLES).orElse(List.of());
		if (values.size() != 6) return;
		AABB box = new AABB(values.get(0), values.get(1), values.get(2), values.get(3), values.get(4), values.get(5));
		AABB now = getBoundingBox();
		// Only undo rounding errors: the position or size may have been edited, e.g. with /data
		double max = 1.0E-4;
		if (Math.abs(box.minX - now.minX) < max && Math.abs(box.minY - now.minY) < max && Math.abs(box.minZ - now.minZ) < max
				&& Math.abs(box.maxX - now.maxX) < max && Math.abs(box.maxY - now.maxY) < max && Math.abs(box.maxZ - now.maxZ) < max) setBoundingBox(box);
	}
}
