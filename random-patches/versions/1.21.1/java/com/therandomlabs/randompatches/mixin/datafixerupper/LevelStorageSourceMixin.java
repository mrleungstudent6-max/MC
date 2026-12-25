package com.therandomlabs.randompatches.mixin.datafixerupper;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import com.mojang.serialization.Dynamic;
import net.minecraft.SharedConstants;
import net.minecraft.world.level.storage.LevelStorageSource;

/** Without DataFixerUpper, a world of another version would be damaged. */
@Mixin(LevelStorageSource.class)
public abstract class LevelStorageSourceMixin {
	@Inject(method = "getLevelDataAndDimensions", at = @At("HEAD"))
	private static void randompatches$checkVersion(Dynamic<?> level, @Coerce Object data, @Coerce Object registry, @Coerce Object registries, CallbackInfoReturnable<?> info) {
		int version = level.get("DataVersion").asInt(-1);
		if (version == SharedConstants.getCurrentVersion().getDataVersion().getVersion()) return;
		throw new IllegalStateException("Worlds last played on another version of Minecraft cannot be loaded while DataFixerUpper is disabled by RandomPatches.");
	}
}
