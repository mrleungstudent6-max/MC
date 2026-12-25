package com.therandomlabs.randompatches.mixin;

import com.mojang.serialization.Codec;
import com.therandomlabs.randompatches.RandomPatches;
import java.util.Arrays;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {
	@Unique
	private static final Codec<List<Double>> RANDOMPATCHES$BOX = Codec.DOUBLE.listOf();

	@Inject(method = "isInWaterOrRain", at = @At("RETURN"), cancellable = true)
	private void randompatches$wetInCauldron(CallbackInfoReturnable<Boolean> info) {
		if (info.getReturnValue() || !RandomPatches.config().miscBugFixes.fixEntitiesNotBeingConsideredWetInCauldrons) return;
		Entity entity = (Entity) (Object) this;
		if (entity.level().getBlockState(entity.blockPosition()).is(Blocks.WATER_CAULDRON)) info.setReturnValue(true);
	}

	/** MC-2025: rounding can make the recomputed box intersect a wall, so the exact one is saved. */
	@Inject(method = "saveWithoutId", at = @At("HEAD"))
	private void randompatches$saveBox(ValueOutput output, CallbackInfo info) {
		if (!RandomPatches.config().miscBugFixes.fixMC2025) return;
		AABB box = ((Entity) (Object) this).getBoundingBox();
		output.store("BoundingBox", RANDOMPATCHES$BOX, Arrays.asList(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ));
	}

	@Inject(method = "load", at = @At("TAIL"))
	private void randompatches$loadBox(ValueInput input, CallbackInfo info) {
		if (!RandomPatches.config().miscBugFixes.fixMC2025) return;
		List<Double> saved = input.read("BoundingBox", RANDOMPATCHES$BOX).orElse(null);
		if (saved == null || saved.size() != 6) return;
		Entity entity = (Entity) (Object) this;
		AABB box = new AABB(saved.get(0), saved.get(1), saved.get(2), saved.get(3), saved.get(4), saved.get(5));
		AABB computed = entity.getBoundingBox();
		// Only undo rounding; the position or size in the data may have been edited
		if (Math.abs(box.minX - computed.minX) < 1E-3 && Math.abs(box.minY - computed.minY) < 1E-3 && Math.abs(box.minZ - computed.minZ) < 1E-3
				&& Math.abs(box.maxX - computed.maxX) < 1E-3 && Math.abs(box.maxY - computed.maxY) < 1E-3 && Math.abs(box.maxZ - computed.maxZ) < 1E-3) {
			entity.setBoundingBox(box);
		}
	}
}
