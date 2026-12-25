package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.config.RPConfig;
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

/** Minecraft refuses to load an entity whose UUID is already in use, so it would be lost. */
@Mixin(PersistentEntitySectionManager.class)
public abstract class PersistentEntitySectionManagerMixin {
	@Shadow
	@Final
	Set<UUID> knownUuids;

	@Inject(method = "addEntity", at = @At("HEAD"))
	private void randompatches$newUuid(EntityAccess access, boolean loaded, CallbackInfoReturnable<Boolean> info) {
		RPConfig.MiscBugFixes config = RandomPatches.config().miscBugFixes;
		if (!loaded || !config.fixDuplicateEntityUUIDs || !(access instanceof Entity) || access instanceof Player || !knownUuids.contains(access.getUUID())) return;
		UUID old = access.getUUID(), id;
		do id = UUID.randomUUID(); while (knownUuids.contains(id));
		((Entity) access).setUUID(id);
		if (config.logFixedDuplicateEntityUUIDs) RandomPatches.logger.info("Changed UUID of duplicate entity {} from {} to {}", access, old, id);
	}
}
