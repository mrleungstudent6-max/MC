package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import java.util.Set;
import java.util.UUID;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PersistentEntitySectionManager.class)
public abstract class PersistentEntitySectionManagerMixin {
	@Shadow @Final private Set<UUID> knownUuids;

	/** Entities loaded from disk with a UUID that is in use would be thrown away by vanilla. */
	@Inject(method = "addEntity", at = @At("HEAD"))
	private void randompatches$newUuid(EntityAccess access, boolean loaded, CallbackInfoReturnable<Boolean> info) {
		if (!loaded || !(access instanceof Entity entity) || entity instanceof Player || !knownUuids.contains(entity.getUUID())
				|| !RandomPatches.config().miscBugFixes.fixDuplicateEntityUUIDs) return;
		UUID old = entity.getUUID(), id;
		do id = UUID.randomUUID();
		while (knownUuids.contains(id));
		entity.setUUID(id);
		if (RandomPatches.config().miscBugFixes.logFixedDuplicateEntityUUIDs) {
			RandomPatches.logger.info("Changing UUID of duplicate entity {} from {} to {}", entity.getType(), old, id);
		}
	}
}
