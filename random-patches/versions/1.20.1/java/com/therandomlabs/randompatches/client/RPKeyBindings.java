package com.therandomlabs.randompatches.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.config.RPConfig;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.NarratorStatus;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.SimpleOptionsSubScreen;
import org.lwjgl.glfw.GLFW;

/** The additional key bindings. A binding that is switched off in the config is null. */
public final class RPKeyBindings {
	public static KeyMapping secondarySprint, dismount, narrator, pause, gui, debugInfo;
	private static final List<KeyMapping> all = new ArrayList<>();

	private RPKeyBindings() {}

	/** Returns the new bindings, which have to be added to the options before these are read. */
	public static KeyMapping[] create() {
		if (all.isEmpty()) {
			RPConfig.KeyBindings config = RandomPatches.config().keyBindings;
			secondarySprint = create(config.secondarySprint, "secondary_sprint", GLFW.GLFW_KEY_W, KeyMapping.CATEGORY_MOVEMENT);
			dismount = create(config.dismount, "dismount", GLFW.GLFW_KEY_LEFT_SHIFT, KeyMapping.CATEGORY_GAMEPLAY);
			narrator = create(config.toggleNarrator, "narrator", InputConstants.UNKNOWN.getValue(), KeyMapping.CATEGORY_MISC);
			pause = create(config.pause, "pause", GLFW.GLFW_KEY_ESCAPE, KeyMapping.CATEGORY_MISC);
			gui = create(config.toggleGUI, "gui", GLFW.GLFW_KEY_F1, KeyMapping.CATEGORY_MISC);
			debugInfo = create(config.toggleDebugInfo, "debug_info", GLFW.GLFW_KEY_F3, KeyMapping.CATEGORY_MISC);
		}
		return all.toArray(new KeyMapping[0]);
	}

	private static KeyMapping create(boolean enabled, String name, int key, String category) {
		if (!enabled) return null;
		KeyMapping mapping = new KeyMapping("key.randompatches." + name, key, category);
		all.add(mapping);
		return mapping;
	}

	public static boolean isOurs(KeyMapping mapping) {
		return all.contains(mapping);
	}

	/** Bindings that are meant to share a key are not shown as a conflict. */
	public static boolean mayShareKey(KeyMapping a, KeyMapping b) {
		Options options = Minecraft.getInstance().options;
		return options != null && (isPair(a, b, secondarySprint, options.keyUp) || isPair(a, b, dismount, options.keyShift));
	}

	private static boolean isPair(KeyMapping a, KeyMapping b, KeyMapping ours, KeyMapping vanilla) {
		return ours != null && (a == ours && b == vanilla || a == vanilla && b == ours);
	}

	public static void keyPressed(int key, int scanCode, int action) {
		boolean matchesDebug = debugInfo != null && debugInfo.matches(key, scanCode);
		onInput(action, narrator != null && narrator.matches(key, scanCode), pause != null && pause.matches(key, scanCode),
				gui != null && gui.matches(key, scanCode), matchesDebug, key);
	}

	public static void mousePressed(int button, int action) {
		onInput(action, narrator != null && narrator.matchesMouse(button), pause != null && pause.matchesMouse(button),
				gui != null && gui.matchesMouse(button), debugInfo != null && debugInfo.matchesMouse(button), Integer.MIN_VALUE);
	}

	private static void onInput(int action, boolean toggleNarrator, boolean togglePause, boolean toggleGui, boolean toggleDebug, int key) {
		Minecraft minecraft = Minecraft.getInstance();
		boolean released = action == GLFW.GLFW_RELEASE;
		Screen screen = minecraft.screen;
		boolean typing = screen != null && screen.getFocused() instanceof EditBox box && box.canConsumeInput();
		if (toggleNarrator && !released && !typing && minecraft.getNarrator().isActive()) toggleNarrator(minecraft, screen);

		if (togglePause && !released) {
			if (screen == null) {
				minecraft.pauseGame(InputConstants.isKeyDown(minecraft.getWindow().getWindow(), GLFW.GLFW_KEY_F3));
				return;
			}
			// Escape closes the screen by itself
			if (screen instanceof PauseScreen && key != GLFW.GLFW_KEY_ESCAPE) screen.onClose();
		}
		if (screen != null) return;

		if (toggleGui && !released) minecraft.options.hideGui = !minecraft.options.hideGui;
		if (!released || debugInfo == null) return;
		// After F3 + another key, releasing F3 does not toggle the debug screen
		boolean combination = key == GLFW.GLFW_KEY_F3 && ((DebugKeyState) minecraft.keyboardHandler).randompatches$resetHandledDebugKey();
		if (toggleDebug && !combination) {
			minecraft.options.renderDebug = !minecraft.options.renderDebug;
			minecraft.options.renderDebugCharts = minecraft.options.renderDebug && Screen.hasShiftDown();
			minecraft.options.renderFpsChart = minecraft.options.renderDebug && Screen.hasAltDown();
		}
	}

	private static void toggleNarrator(Minecraft minecraft, Screen screen) {
		boolean wasOff = minecraft.options.narrator().get() == NarratorStatus.OFF;
		minecraft.options.narrator().set(NarratorStatus.byId(minecraft.options.narrator().get().getId() + 1));
		if (screen instanceof SimpleOptionsSubScreen options) options.updateNarratorButton();
		if (wasOff && screen != null) screen.narrationEnabled();
	}
}
