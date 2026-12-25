package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.client.model.VillagerModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Also used by the witch. */
@Mixin(VillagerModel.class)
public abstract class VillagerModelMixin {
	@ModifyConstant(method = "createBodyModel", constant = @Constant(floatValue = 18))
	private static float randompatches$robeHeight(float height) {
		return RandomPatches.config().clientBugFixes.fixVillagerRobeTextures ? 20 : height;
	}
}
