package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** MC-93826: only the server knows that an animal is still in love, but there addParticle does nothing. */
@Mixin(Animal.class)
public abstract class AnimalMixin {
	@Redirect(method = "aiStep", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"))
	private void randompatches$hearts(Level level, ParticleOptions particle, double x, double y, double z, double xa, double ya, double za) {
		if (level instanceof ServerLevel server && RandomPatches.config().miscBugFixes.fixAnimalBreedingHearts) {
			server.sendParticles(particle, x, y, z, 1, xa, ya, za, 0);
		} else {
			level.addParticle(particle, x, y, z, xa, ya, za);
		}
	}
}
