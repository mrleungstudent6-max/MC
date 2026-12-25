package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;

@Mixin(Entity.class)
public abstract class EntityMixin {
	@Inject(method = {"isInWaterOrRain", "isInWaterRainOrBubble"}, at = @At("RETURN"), cancellable = true)
	private void randompatches$wetInCauldrons(CallbackInfoReturnable<Boolean> info) {
		if (info.getReturnValue() || !RandomPatches.config().miscBugFixes.fixEntitiesNotBeingConsideredWetInCauldrons) return;
		Entity entity = (Entity) (Object) this;
		if (entity.level().getBlockState(entity.blockPosition()).is(Blocks.WATER_CAULDRON)) info.setReturnValue(true);
	}
}
