package com.therandomlabs.randompatches.mixin.datafixerupper;

import com.mojang.datafixers.DataFixer;
import com.mojang.serialization.Dynamic;
import com.therandomlabs.randompatches.RandomPatches;
import java.io.IOException;
import java.nio.file.Path;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelStorageSource.class)
public abstract class LevelStorageSourceMixin {
	/** Loading a world of another version without converting it would destroy it. */
	@Inject(method = "readLevelDataTagFixed", at = @At("HEAD"))
	private static void randompatches$checkVersion(Path path, DataFixer fixer, CallbackInfoReturnable<Dynamic<?>> info) throws IOException {
		CompoundTag data = NbtIo.readCompressed(path, NbtAccounter.uncompressedQuota()).getCompoundOrEmpty("Data");
		if (NbtUtils.getDataVersion(data) != SharedConstants.getCurrentVersion().dataVersion().version()) {
			String message = "Worlds last played on another version of Minecraft cannot be loaded while DataFixerUpper is disabled by RandomPatches.";
			RandomPatches.logger.error(message);
			throw new IOException(message);
		}
	}
}
