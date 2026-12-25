package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import java.util.Set;
import java.util.UUID;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** MC-95649: vanilla deletes an entity from a chunk if its UUID is already used; it gets a new one instead. */
@Mixin(PersistentEntitySectionManager.class)
public abstract class PersistentEntitySectionManagerMixin {
	@Unique private static final RandomSource RANDOMPATCHES$RANDOM = RandomSource.create();

	@Shadow @Final private Set<UUID> knownUuids;

	// Forge and NeoForge split this method, but keep the vanilla signature
	@Inject(method = "addEntity(Lnet/minecraft/world/level/entity/EntityAccess;Z)Z", at = @At("HEAD"))
	private void randompatches$newUuid(EntityAccess access, boolean loaded, CallbackInfoReturnable<Boolean> info) {
		if (!loaded || !(access instanceof Entity entity) || entity instanceof Player || !knownUuids.contains(entity.getUUID())
				|| !RandomPatches.config().miscBugFixes.fixDuplicateEntityUUIDs) return;
		UUID old = entity.getUUID(), uuid;
		do uuid = Mth.createInsecureUUID(RANDOMPATCHES$RANDOM);
		while (knownUuids.contains(uuid));
		entity.setUUID(uuid);
		if (RandomPatches.config().miscBugFixes.logFixedDuplicateEntityUUIDs) {
			RandomPatches.logger.info("Changed the UUID of the duplicate entity {} from {} to {}", entity.getType(), old, uuid);
		}
	}
}
