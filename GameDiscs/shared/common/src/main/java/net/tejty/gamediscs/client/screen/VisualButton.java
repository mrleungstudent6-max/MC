package net.tejty.gamediscs.client.screen;

import net.tejty.gamediscs.client.GameGraphics;
import net.minecraft.resources.Identifier;

public record VisualButton(
        Identifier image,
        int imageWidth,
        int imageHeight,
        int x,
        int y,
        int width,
        int height,
        int sourceX,
        int sourceY,
        int shift
) {
    public void render(GameGraphics graphics, int x, int y, boolean pressed) {
        graphics.blit(image, x + this.x, y + this.y, sourceX, pressed ? this.shift + sourceY : sourceY, width, height, imageWidth, imageHeight);
    }
}

