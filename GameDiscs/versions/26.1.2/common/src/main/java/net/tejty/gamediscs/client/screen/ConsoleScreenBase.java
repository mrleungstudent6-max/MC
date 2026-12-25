package net.tejty.gamediscs.client.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.tejty.gamediscs.client.GameGraphics;

/**
 * Connects the console screen to the Screen class of this Minecraft version.
 */
public abstract class ConsoleScreenBase extends Screen {
    protected ConsoleScreenBase(Component title) {
        super(title);
    }

    protected abstract void renderConsole(GameGraphics graphics);

    protected abstract void renderConsoleBackground(GameGraphics graphics);

    protected abstract boolean consoleKeyPressed(int key);

    protected abstract boolean consoleKeyReleased(int key);

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        renderConsole(new GameGraphics(graphics));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        renderConsoleBackground(new GameGraphics(graphics));
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        boolean handled = consoleKeyPressed(event.key());
        return super.keyPressed(event) || handled;
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        boolean handled = consoleKeyReleased(event.key());
        return super.keyReleased(event) || handled;
    }
}
