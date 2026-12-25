package com.therandomlabs.randompatches.mixin.datafixerupper;

import net.minecraft.SharedConstants;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;
import net.minecraft.world.level.storage.WorldData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Without the data fixer, a world of another version would be damaged: refuse to load it before anything is written. */
@Mixin(LevelStorageSource.LevelStorageAccess.class)
public abstract class LevelStorageAccessMixin {
	@Shadow
	public abstract LevelSummary getSummary();

	@Inject(method = "getDataTag", at = @At("HEAD"))
	private void randompatches$checkVersion(CallbackInfoReturnable<WorldData> info) {
		LevelSummary summary = getSummary();
		if (summary != null && summary.levelVersion().minecraftVersion().getVersion() != SharedConstants.getCurrentVersion().getWorldVersion()) {
			throw new IllegalStateException("Worlds last played on another version of Minecraft cannot be loaded while DataFixerUpper is disabled by RandomPatches.");
		}
	}
}
