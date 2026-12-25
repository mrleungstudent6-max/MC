package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import java.util.Set;
import java.util.UUID;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntityLookup;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PersistentEntitySectionManager.class)
public abstract class PersistentEntitySectionManagerMixin {
	@Shadow
	@Final
	private Set<UUID> knownUuids;

	@Shadow
	@Final
	private EntityLookup<?> visibleEntityStorage;

	/** Entities loaded from a chunk whose UUID is already taken would be dropped; they get a new one instead. */
	@Inject(method = "addEntity(Lnet/minecraft/world/level/entity/EntityAccess;Z)Z", at = @At("HEAD"))
	private void randompatches$newUuid(EntityAccess added, boolean loaded, CallbackInfoReturnable<Boolean> info) {
		if (!loaded || !(added instanceof Entity entity) || entity instanceof Player || !knownUuids.contains(entity.getUUID())
				|| visibleEntityStorage.getEntity(entity.getUUID()) == entity || !RandomPatches.config().miscBugFixes.fixDuplicateEntityUUIDs) return;
		UUID old = entity.getUUID(), uuid;
		do uuid = UUID.randomUUID(); while (knownUuids.contains(uuid));
		entity.setUUID(uuid);
		if (RandomPatches.config().miscBugFixes.logFixedDuplicateEntityUUIDs) {
			RandomPatches.logger.info("Changing UUID of duplicate entity {} from {} to {}", entity.getType(), old, uuid);
		}
	}
}
