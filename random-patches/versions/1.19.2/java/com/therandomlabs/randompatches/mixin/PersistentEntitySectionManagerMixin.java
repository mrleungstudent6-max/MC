package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import java.util.Set;
import java.util.UUID;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PersistentEntitySectionManager.class)
public abstract class PersistentEntitySectionManagerMixin<T extends EntityAccess> {
	@Shadow @Final Set<UUID> knownUuids;

	@Shadow public abstract LevelEntityGetter<T> getEntityGetter();

	/** @param loaded whether the entity comes from the world files, as opposed to a new one */
	//#if forge
	@Inject(method = "addEntityWithoutEvent", at = @At("HEAD"), remap = false)
	//#else
	@Inject(method = "addEntity", at = @At("HEAD"))
	//#endif
	private void randompatches$fixDuplicate(EntityAccess access, boolean loaded, CallbackInfoReturnable<Boolean> info) {
		if (!loaded || !(access instanceof Entity) || access instanceof Player || !knownUuids.contains(access.getUUID())
				|| !RandomPatches.config().miscBugFixes.fixDuplicateEntityUUIDs) return;
		UUID old = access.getUUID(), id;
		if (getEntityGetter().get(old) == access) return;
		do id = Mth.createInsecureUUID(); while (knownUuids.contains(id));
		((Entity) access).setUUID(id);
		if (RandomPatches.config().miscBugFixes.logFixedDuplicateEntityUUIDs) {
			RandomPatches.logger.info("Changed the UUID of the duplicate entity {} from {} to {}", ((Entity) access).getType().getDescriptionId(), old, id);
		}
	}
}
