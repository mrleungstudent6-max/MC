package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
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
	@Shadow public abstract Level level();

	@Shadow public abstract BlockPos blockPosition();

	@Shadow public abstract AABB getBoundingBox();

	@Shadow public abstract void setBoundingBox(AABB box);

	@Inject(method = {"isInWaterOrRain", "isInWaterRainOrBubble"}, at = @At("RETURN"), cancellable = true)
	private void randompatches$wetInCauldron(CallbackInfoReturnable<Boolean> info) {
		if (!info.getReturnValue() && RandomPatches.config().miscBugFixes.fixEntitiesNotBeingConsideredWetInCauldrons
				&& level().getBlockState(blockPosition()).is(Blocks.WATER_CAULDRON)) info.setReturnValue(true);
	}

	/** MC-2025: a box computed again from the position may be rounded differently and then intersects a wall. */
	@Inject(method = "saveWithoutId", at = @At("RETURN"))
	private void randompatches$saveBox(CompoundTag tag, CallbackInfoReturnable<CompoundTag> info) {
		if (!RandomPatches.config().miscBugFixes.fixMC2025) return;
		AABB box = getBoundingBox();
		ListTag list = new ListTag();
		for (double value : new double[] {box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ}) list.add(DoubleTag.valueOf(value));
		tag.put("BoundingBox", list);
	}

	@Inject(method = "load", at = @At("TAIL"))
	private void randompatches$loadBox(CompoundTag tag, CallbackInfo info) {
		if (!RandomPatches.config().miscBugFixes.fixMC2025) return;
		ListTag list = tag.getList("BoundingBox", Tag.TAG_DOUBLE);
		if (list.size() != 6) return;
		AABB saved = new AABB(list.getDouble(0), list.getDouble(1), list.getDouble(2), list.getDouble(3), list.getDouble(4), list.getDouble(5));
		// Only undo rounding errors: the position or size may have been edited since
		AABB box = getBoundingBox();
		if (near(saved.minX, box.minX) && near(saved.minY, box.minY) && near(saved.minZ, box.minZ)
				&& near(saved.maxX, box.maxX) && near(saved.maxY, box.maxY) && near(saved.maxZ, box.maxZ)) setBoundingBox(saved);
	}

	@Unique
	private static boolean near(double a, double b) {
		return Math.abs(a - b) < 1.0E-3;
	}
}
