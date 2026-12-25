package com.therandomlabs.randompatches.mixin.datafixerupper;

import net.minecraft.SharedConstants;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Without the data fixer, a world from another version would be damaged. */
@Mixin(LevelStorageSource.LevelStorageAccess.class)
public abstract class LevelStorageAccessMixin {
	@Shadow public abstract LevelSummary getSummary();

	@Inject(method = "getDataTag", at = @At("HEAD"))
	private void randompatches$refuseOtherVersions(CallbackInfoReturnable<?> info) {
		LevelSummary summary = getSummary();
		if (summary != null && summary.levelVersion().minecraftVersion().getVersion() != SharedConstants.getCurrentVersion().getDataVersion().getVersion()) {
			throw new IllegalStateException("Worlds last played on another version of Minecraft cannot be loaded while DataFixerUpper is disabled by RandomPatches.");
		}
	}
}
