package net.tejty.gamediscs.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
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
        boolean handled = consoleKeyPressed(consoleKey(event));
        return super.keyPressed(event) || handled;
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        boolean handled = consoleKeyReleased(consoleKey(event));
        return super.keyReleased(event) || handled;
    }

    /**
     * This Minecraft version uses SDL key codes, the console screen uses the GLFW ones of the older versions
     */
    private static int consoleKey(KeyEvent event) {
        return switch (event.key()) {
            case InputConstants.KEY_W -> 87;
            case InputConstants.KEY_A -> 65;
            case InputConstants.KEY_S -> 83;
            case InputConstants.KEY_D -> 68;
            case InputConstants.KEY_Q -> 81;
            case InputConstants.KEY_R -> 82;
            case InputConstants.KEY_SPACE -> 32;
            case InputConstants.KEY_RETURN -> 257;
            default -> -1;
        };
    }
}
