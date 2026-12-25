package net.tejty.gamediscs.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * The drawing methods used by the games, they have different names in every Minecraft version.
 */
public record GameGraphics(GuiGraphicsExtractor gui) {
    public void blit(Identifier image, int x, int y, float u, float v, int width, int height, int imageWidth, int imageHeight) {
        gui.blit(RenderPipelines.GUI_TEXTURED, image, x, y, u, v, width, height, imageWidth, imageHeight);
    }

    public void drawString(Font font, Component text, int x, int y, int color, boolean shadow) {
        gui.text(font, text, x, y, color, shadow);
    }

    public void drawString(Font font, String text, int x, int y, int color, boolean shadow) {
        gui.text(font, text, x, y, color, shadow);
    }

    public void enableScissor(int x1, int y1, int x2, int y2) {
        gui.enableScissor(x1, y1, x2, y2);
    }

    public void disableScissor() {
        gui.disableScissor();
    }
}
