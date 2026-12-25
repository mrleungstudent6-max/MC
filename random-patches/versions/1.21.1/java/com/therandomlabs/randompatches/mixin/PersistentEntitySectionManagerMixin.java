package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import java.util.Set;
import java.util.UUID;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;

/** Vanilla deletes entities with a UUID that is already used; entities loaded from disk get a new one instead. */
@Mixin(PersistentEntitySectionManager.class)
public abstract class PersistentEntitySectionManagerMixin {
	@Shadow
	@Final
	Set<UUID> knownUuids;

	@Inject(method = "addEntity", at = @At("HEAD"))
	private void randompatches$newUuid(EntityAccess access, boolean loaded, CallbackInfoReturnable<Boolean> info) {
		if (!loaded || !(access instanceof Entity) || access instanceof Player || !knownUuids.contains(access.getUUID())
				|| !RandomPatches.config().miscBugFixes.fixDuplicateEntityUUIDs) return;
		UUID old = access.getUUID(), uuid;
		do uuid = UUID.randomUUID(); while (knownUuids.contains(uuid));
		((Entity) access).setUUID(uuid);
		if (RandomPatches.config().miscBugFixes.logFixedDuplicateEntityUUIDs) {
			RandomPatches.logger.info("Changing UUID of duplicate entity {} from {} to {}", ((Entity) access).getType().getDescriptionId(), old, uuid);
		}
	}
}
