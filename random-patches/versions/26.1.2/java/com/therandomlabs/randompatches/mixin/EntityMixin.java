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
	@Shadow
	public abstract AABB getBoundingBox();

	@Shadow
	public abstract void setBoundingBox(AABB box);

	@Shadow
	public abstract BlockPos blockPosition();

	@Shadow
	public abstract Level level();

	@Inject(method = "isInWaterOrRain", at = @At("RETURN"), cancellable = true)
	private void randompatches$wetInCauldron(CallbackInfoReturnable<Boolean> info) {
		if (!info.getReturnValue() && RandomPatches.config().miscBugFixes.fixEntitiesNotBeingConsideredWetInCauldrons
				&& level().getBlockState(blockPosition()).is(Blocks.WATER_CAULDRON)) info.setReturnValue(true);
	}

	/** MC-2025: a box calculated again from the position can be slightly different and then intersect a wall. */
	@Inject(method = "saveWithoutId", at = @At("TAIL"))
	private void randompatches$saveBox(ValueOutput output, CallbackInfo info) {
		if (!RandomPatches.config().miscBugFixes.fixMC2025) return;
		AABB box = getBoundingBox();
		output.store("BoundingBox", Codec.DOUBLE.listOf(), List.of(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ));
	}

	@Inject(method = "load", at = @At("TAIL"))
	private void randompatches$loadBox(ValueInput input, CallbackInfo info) {
		if (!RandomPatches.config().miscBugFixes.fixMC2025) return;
		List<Double> values = input.read("BoundingBox", Codec.DOUBLE.listOf()).orElse(List.of());
		if (values.size() != 6) return;
		AABB saved = new AABB(values.get(0), values.get(1), values.get(2), values.get(3), values.get(4), values.get(5));
		// Only rounding errors are corrected: the position or size may have been changed on purpose
		AABB now = getBoundingBox();
		if (randompatches$near(saved.minX, now.minX) && randompatches$near(saved.minY, now.minY) && randompatches$near(saved.minZ, now.minZ)
				&& randompatches$near(saved.maxX, now.maxX) && randompatches$near(saved.maxY, now.maxY) && randompatches$near(saved.maxZ, now.maxZ)) setBoundingBox(saved);
	}

	@Unique
	private static boolean randompatches$near(double a, double b) {
		return Math.abs(a - b) < 1.0E-3;
	}
}
