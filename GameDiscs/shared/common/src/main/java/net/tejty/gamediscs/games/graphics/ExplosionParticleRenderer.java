package net.tejty.gamediscs.games.graphics;

import net.tejty.gamediscs.client.GameGraphics;
import net.minecraft.resources.Identifier;
import net.tejty.gamediscs.GameDiscsMod;
import net.tejty.gamediscs.games.util.Particle;

public class ExplosionParticleRenderer extends Renderer {
    private final MultiImage image;
    private final Particle particle;

    public ExplosionParticleRenderer(Particle particle) {
        image = new MultiImage(Identifier.fromNamespaceAndPath(GameDiscsMod.MOD_ID, "textures/games/sprite/explosion.png"), 2, 16, 8);
        this.particle = particle;
    }

    @Override
    public void render(GameGraphics graphics, int posX, int posY) {
        image.setImage((int)((Math.sqrt(particle.getVelocity().lengthSquared())) * 4)).render(graphics, posX, posY);
    }
}
