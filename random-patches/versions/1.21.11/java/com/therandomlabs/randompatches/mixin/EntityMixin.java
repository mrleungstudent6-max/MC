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
	@Unique
	private static final Codec<List<Double>> RANDOMPATCHES$BOX_CODEC = Codec.DOUBLE.listOf();

	@Shadow
	public abstract AABB getBoundingBox();

	@Shadow
	public abstract void setBoundingBox(AABB box);

	@Shadow
	public abstract Level level();

	@Shadow
	public abstract BlockPos blockPosition();

	@Inject(method = "isInWaterOrRain", at = @At("RETURN"), cancellable = true)
	private void randompatches$wetInCauldron(CallbackInfoReturnable<Boolean> info) {
		if (!info.getReturnValue() && RandomPatches.config().miscBugFixes.fixEntitiesNotBeingConsideredWetInCauldrons
				&& level().getBlockState(blockPosition()).is(Blocks.WATER_CAULDRON)) info.setReturnValue(true);
	}

	/** MC-2025: a box calculated again from the rounded position can touch a wall. */
	@Inject(method = "saveWithoutId", at = @At("HEAD"))
	private void randompatches$saveBox(ValueOutput output, CallbackInfo info) {
		if (!RandomPatches.config().miscBugFixes.fixMC2025) return;
		AABB box = getBoundingBox();
		output.store("BoundingBox", RANDOMPATCHES$BOX_CODEC, List.of(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ));
	}

	@Inject(method = "load", at = @At("TAIL"))
	private void randompatches$loadBox(ValueInput input, CallbackInfo info) {
		if (!RandomPatches.config().miscBugFixes.fixMC2025) return;
		List<Double> saved = input.read("BoundingBox", RANDOMPATCHES$BOX_CODEC).orElse(null);
		if (saved == null || saved.size() != 6) return;
		AABB box = new AABB(saved.get(0), saved.get(1), saved.get(2), saved.get(3), saved.get(4), saved.get(5));
		// Only for rounding errors: the position may have been changed since, for example by commands or structures
		AABB now = getBoundingBox();
		double difference = Math.max(Math.max(Math.max(Math.abs(box.minX - now.minX), Math.abs(box.minY - now.minY)), Math.abs(box.minZ - now.minZ)),
				Math.max(Math.max(Math.abs(box.maxX - now.maxX), Math.abs(box.maxY - now.maxY)), Math.abs(box.maxZ - now.maxZ)));
		if (difference < 1.0E-3) setBoundingBox(box);
	}
}
