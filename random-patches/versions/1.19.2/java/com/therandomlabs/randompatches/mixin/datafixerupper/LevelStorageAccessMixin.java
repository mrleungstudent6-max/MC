package com.therandomlabs.randompatches.mixin.datafixerupper;

import net.minecraft.SharedConstants;
import net.minecraft.locale.Language;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;
import net.minecraft.world.level.storage.WorldData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Refuses to load worlds of other versions, because nothing would convert them. */
@Mixin(LevelStorageSource.LevelStorageAccess.class)
public abstract class LevelStorageAccessMixin {
	@Shadow public abstract LevelSummary getSummary();

	@Inject(method = "getDataTag", at = @At("HEAD"))
	private void randompatches$checkVersion(CallbackInfoReturnable<WorldData> info) {
		LevelSummary summary = getSummary();
		if (summary == null) return;
		if (summary.requiresManualConversion() || summary.levelVersion().minecraftVersion().getVersion() != SharedConstants.getCurrentVersion().getWorldVersion()) {
			throw new IllegalStateException(Language.getInstance().getOrDefault("randompatches.datafixerupper_disabled"));
		}
	}
}
