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
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import org.lwjgl.glfw.GLFW;

/** The additional key bindings. A disabled one is null. */
public final class KeyBindingHandler {
	private static final List<KeyMapping> KEYS = new ArrayList<>();
	private static final int MOUSE = Integer.MIN_VALUE;

	public static final KeyMapping SECONDARY_SPRINT, DISMOUNT, NARRATOR, PAUSE, GUI, DEBUG_INFO;

	static {
		RPConfig.KeyBindings config = RandomPatches.config().keyBindings;
		SECONDARY_SPRINT = create(config.secondarySprint, "secondary_sprint", GLFW.GLFW_KEY_W, KeyMapping.CATEGORY_MOVEMENT);
		DISMOUNT = create(config.dismount, "dismount", GLFW.GLFW_KEY_LEFT_SHIFT, KeyMapping.CATEGORY_GAMEPLAY);
		NARRATOR = create(config.toggleNarrator, "narrator", InputConstants.UNKNOWN.getValue(), KeyMapping.CATEGORY_MISC);
		PAUSE = create(config.pause, "pause", GLFW.GLFW_KEY_ESCAPE, KeyMapping.CATEGORY_MISC);
		GUI = create(config.toggleGUI, "gui", GLFW.GLFW_KEY_F1, KeyMapping.CATEGORY_MISC);
		DEBUG_INFO = create(config.toggleDebugInfo, "debug_info", GLFW.GLFW_KEY_F3, KeyMapping.CATEGORY_MISC);
	}

	private KeyBindingHandler() {}

	private static KeyMapping create(boolean enabled, String name, int key, String category) {
		if (!enabled) return null;
		KeyMapping mapping = new KeyMapping("key.randompatches." + name, key, category);
		KEYS.add(mapping);
		return mapping;
	}

	public static List<KeyMapping> keys() {
		return KEYS;
	}

	/** These have the same key by default, that is no conflict. */
	public static boolean mayShareKey(KeyMapping a, KeyMapping b) {
		Options options = Minecraft.getInstance().options;
		if (options == null) return false;
		return isPair(a, b, SECONDARY_SPRINT, options.keyUp) || isPair(a, b, DISMOUNT, options.keyShift);
	}

	private static boolean isPair(KeyMapping a, KeyMapping b, KeyMapping own, KeyMapping vanilla) {
		return own != null && (a == own && b == vanilla || a == vanilla && b == own);
	}

	private static boolean matches(KeyMapping mapping, int key, int scanCode) {
		return mapping != null && (scanCode == MOUSE ? mapping.matchesMouse(key) : mapping.matches(key, scanCode));
	}

	public static void onNarratorKey(int key, int scanCode, int action) {
		if (action != GLFW.GLFW_PRESS || !matches(NARRATOR, key, scanCode)) return;
		Minecraft minecraft = Minecraft.getInstance();
		Screen screen = minecraft.screen;
		if (screen instanceof KeyBindsScreen || screen != null && screen.getFocused() instanceof EditBox && ((EditBox) screen.getFocused()).canConsumeInput()) return;
		if (!minecraft.getNarrator().isActive()) return;
		boolean wasOff = minecraft.options.narrator().get() == NarratorStatus.OFF;
		minecraft.options.narrator().set(NarratorStatus.byId(minecraft.options.narrator().get().getId() + 1));
		minecraft.options.save();
		if (screen != null) screen.updateNarratorStatus(wasOff);
	}

	public static void onMouse(int button, int action) {
		onNarratorKey(button, MOUSE, action);
		onKey(button, MOUSE, action, false);
	}

	/** @param usedWithF3 the key is F3 and was used for a combination like F3 + B */
	public static void onKey(int key, int scanCode, int action, boolean usedWithF3) {
		Minecraft minecraft = Minecraft.getInstance();
		Screen screen = minecraft.screen;
		boolean inGame = screen == null || screen instanceof PauseScreen && !((PauseScreen) screen).showsPauseMenu();
		if (action == GLFW.GLFW_PRESS && matches(PAUSE, key, scanCode)) {
			if (screen == null) minecraft.pauseGame(InputConstants.isKeyDown(minecraft.getWindow().getWindow(), GLFW.GLFW_KEY_F3));
			else if (screen instanceof PauseScreen) screen.onClose();
		}
		if (!inGame) return;
		if (action == GLFW.GLFW_PRESS && matches(GUI, key, scanCode)) minecraft.options.hideGui = !minecraft.options.hideGui;
		if (action == GLFW.GLFW_RELEASE && !usedWithF3 && matches(DEBUG_INFO, key, scanCode)) minecraft.getDebugOverlay().toggleOverlay();
	}
}
