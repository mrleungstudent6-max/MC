package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Animal.class)
public abstract class AnimalMixin {
	/** The love timer only runs on the server, where addParticle does nothing. */
	@Redirect(method = "aiStep", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"))
	private void randompatches$hearts(Level level, ParticleOptions particle, double x, double y, double z, double dx, double dy, double dz) {
		if (level instanceof ServerLevel && RandomPatches.config().miscBugFixes.fixAnimalBreedingHearts) {
			((ServerLevel) level).sendParticles(particle, x, y, z, 1, dx, dy, dz, 0);
		} else {
			level.addParticle(particle, x, y, z, dx, dy, dz);
		}
	}
}
