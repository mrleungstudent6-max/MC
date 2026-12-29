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
	/** The client does not know how long an animal is in love, and addParticle does nothing on the server. */
	@Redirect(method = "aiStep", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"))
	private void randompatches$breedingHearts(Level level, ParticleOptions particle, double x, double y, double z, double dx, double dy, double dz) {
		if (level instanceof ServerLevel server && RandomPatches.config().miscBugFixes.fixAnimalBreedingHearts) {
			server.sendParticles(particle, x, y, z, 1, dx, dy, dz, 0);
		} else {
			level.addParticle(particle, x, y, z, dx, dy, dz);
		}
	}
}
