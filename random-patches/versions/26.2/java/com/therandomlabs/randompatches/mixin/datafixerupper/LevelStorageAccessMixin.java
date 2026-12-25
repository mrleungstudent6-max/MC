package com.therandomlabs.randompatches.mixin.datafixerupper;

import com.mojang.serialization.Dynamic;
import java.io.IOException;
import net.minecraft.SharedConstants;
import net.minecraft.locale.Language;
import net.minecraft.nbt.NbtUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Refuses worlds of other versions: without DataFixerUpper they would be damaged. */
@Mixin(targets = "net.minecraft.world.level.storage.LevelStorageSource$LevelStorageAccess")
public abstract class LevelStorageAccessMixin {
	@Inject(method = "getUnfixedDataTag", at = @At("RETURN"))
	private void randompatches$checkVersion(boolean useFallback, CallbackInfoReturnable<Dynamic<?>> info) throws IOException {
		if (NbtUtils.getDataVersion(info.getReturnValue()) != SharedConstants.getCurrentVersion().dataVersion().version()) {
			throw new IOException(Language.getInstance().getOrDefault("randompatches.datafixerupper_disabled",
					"Worlds of other Minecraft versions cannot be loaded while DataFixerUpper is disabled by RandomPatches"));
		}
	}
}
