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
	@Shadow @Final Set<UUID> knownUuids;

	/** Minecraft drops an entity loaded from a chunk if its UUID is in use; it gets a new one instead. */
	@Inject(method = "addEntity", at = @At("HEAD"))
	private void randompatches$fixDuplicateUuid(EntityAccess access, boolean loaded, CallbackInfoReturnable<Boolean> info) {
		if (!loaded || !(access instanceof Entity entity) || entity instanceof Player || !knownUuids.contains(entity.getUUID())
				|| !RandomPatches.config().miscBugFixes.fixDuplicateEntityUUIDs) return;
		UUID old = entity.getUUID(), changed;
		do changed = UUID.randomUUID(); while (knownUuids.contains(changed));
		entity.setUUID(changed);
		if (RandomPatches.config().miscBugFixes.logFixedDuplicateEntityUUIDs) {
			RandomPatches.logger.info("Changed UUID of duplicate entity {} from {} to {}", entity.getType().getDescriptionId(), old, changed);
		}
	}
}
