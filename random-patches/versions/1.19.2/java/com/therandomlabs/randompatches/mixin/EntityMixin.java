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
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {
	@Shadow public Level level;

	@Shadow public abstract AABB getBoundingBox();

	@Shadow public abstract void setBoundingBox(AABB box);

	@Shadow public abstract BlockPos blockPosition();

	@Inject(method = {"isInWaterOrRain", "isInWaterRainOrBubble"}, at = @At("RETURN"), cancellable = true)
	private void randompatches$wetInCauldron(CallbackInfoReturnable<Boolean> info) {
		if (!info.getReturnValueZ() && RandomPatches.config().miscBugFixes.fixEntitiesNotBeingConsideredWetInCauldrons
				&& level.getBlockState(blockPosition()).is(Blocks.WATER_CAULDRON)) info.setReturnValue(true);
	}

	// MC-2025: rounding errors make the box smaller when it is calculated again after loading, so that it is inside of a wall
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
		AABB box = getBoundingBox();
		double[] current = {box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ};
		// Only for rounding errors; the position may have been changed in the data
		for (int i = 0; i < 6; i++) if (!(Math.abs(current[i] - list.getDouble(i)) < 1e-3)) return;
		setBoundingBox(new AABB(list.getDouble(0), list.getDouble(1), list.getDouble(2), list.getDouble(3), list.getDouble(4), list.getDouble(5)));
	}
}
