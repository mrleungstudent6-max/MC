package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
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
	public Level level;

	@Shadow
	public abstract AABB getBoundingBox();

	@Shadow
	public abstract void setBoundingBox(AABB box);

	@Shadow
	public abstract BlockPos blockPosition();

	@Shadow
	public abstract double getX();

	@Shadow
	public abstract double getY();

	@Shadow
	public abstract double getZ();

	/** Used for Riptide and Conduit Power. */
	@Inject(method = "isInWaterOrRain", at = @At("RETURN"), cancellable = true)
	private void randompatches$wetInCauldron(CallbackInfoReturnable<Boolean> info) {
		if (!info.getReturnValue() && RandomPatches.config().miscBugFixes.fixEntitiesNotBeingConsideredWetInCauldrons
				&& level.getBlockState(blockPosition()).is(Blocks.WATER_CAULDRON)) info.setReturnValue(true);
	}

	/** MC-2025: because of rounding, the box computed from the position after loading may intersect a wall, so the real box is saved. */
	@Inject(method = "saveWithoutId", at = @At("RETURN"))
	private void randompatches$saveBoundingBox(CompoundTag tag, CallbackInfoReturnable<CompoundTag> info) {
		if (!RandomPatches.config().miscBugFixes.fixMC2025) return;
		AABB box = getBoundingBox();
		ListTag list = new ListTag();
		for (double value : new double[] {box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ}) list.add(DoubleTag.valueOf(value));
		tag.put("BoundingBox", list);
	}

	@Inject(method = "load", at = @At("TAIL"))
	private void randompatches$loadBoundingBox(CompoundTag tag, CallbackInfo info) {
		if (!RandomPatches.config().miscBugFixes.fixMC2025) return;
		ListTag list = tag.getList("BoundingBox", 6);
		if (list.size() != 6) return;
		AABB saved = new AABB(list.getDouble(0), list.getDouble(1), list.getDouble(2), list.getDouble(3), list.getDouble(4), list.getDouble(5));
		AABB box = getBoundingBox();
		// Not if the entity was moved (structures, commands) or changed its size: only rounding errors are of interest
		if (randompatches$near(saved.minX, box.minX) && randompatches$near(saved.minY, box.minY) && randompatches$near(saved.minZ, box.minZ)
				&& randompatches$near(saved.maxX, box.maxX) && randompatches$near(saved.maxY, box.maxY) && randompatches$near(saved.maxZ, box.maxZ)) setBoundingBox(saved);
	}

	@Unique
	private static boolean randompatches$near(double a, double b) {
		return Math.abs(a - b) < 1.0E-3;
	}
}
