package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import java.util.Set;
import java.util.UUID;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PersistentEntitySectionManager.class)
public abstract class PersistentEntitySectionManagerMixin {
	@Shadow
	@Final
	private Set<UUID> knownUuids;

	/** Without this, Minecraft drops a loaded entity whose UUID is already used. */
	@Inject(method = "addEntityUuid", at = @At("HEAD"))
	private void randompatches$newUuid(EntityAccess access, CallbackInfoReturnable<Boolean> info) {
		if (!randompatches$loading || !(access instanceof Entity entity) || !knownUuids.contains(entity.getUUID())) return;
		UUID old = entity.getUUID(), uuid;
		do uuid = UUID.randomUUID(); while (knownUuids.contains(uuid));
		entity.setUUID(uuid);
		if (RandomPatches.config().miscBugFixes.logFixedDuplicateEntityUUIDs) RandomPatches.logger.info("Changing UUID of duplicate entity {} from {} to {}", entity.getType(), old, uuid);
	}

	@Unique
	private boolean randompatches$loading;

	@Inject(method = "processPendingLoads", at = @At("HEAD"))
	private void randompatches$startLoading(CallbackInfo info) {
		randompatches$loading = RandomPatches.config().miscBugFixes.fixDuplicateEntityUUIDs;
	}

	@Inject(method = "processPendingLoads", at = @At("RETURN"))
	private void randompatches$endLoading(CallbackInfo info) {
		randompatches$loading = false;
	}
}
