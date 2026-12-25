package com.therandomlabs.randompatches.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.config.RPConfig;
import com.therandomlabs.randompatches.mixin.client.KeyMappingAccessor;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.NarratorStatus;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.SimpleOptionsSubScreen;
import net.minecraft.client.gui.screens.controls.KeyBindsScreen;
import org.apache.commons.lang3.ArrayUtils;
import org.lwjgl.glfw.GLFW;

/** The added key bindings. Those that are switched off are null. */
public final class RPKeys {
	public static KeyMapping secondarySprint, dismount, narrator, pause, gui, debugInfo;

	private RPKeys() {}

	public static KeyMapping[] register(KeyMapping[] keys) {
		RPConfig.KeyBindings config = RandomPatches.config().keyBindings;
		if (config.secondarySprint) keys = ArrayUtils.add(keys, secondarySprint = create("secondary_sprint", GLFW.GLFW_KEY_W, KeyMapping.CATEGORY_MOVEMENT));
		if (config.dismount) keys = ArrayUtils.add(keys, dismount = create("dismount", GLFW.GLFW_KEY_LEFT_SHIFT, KeyMapping.CATEGORY_GAMEPLAY));
		// Unbound: Ctrl + B, as without the mod
		if (config.toggleNarrator) keys = ArrayUtils.add(keys, narrator = create("narrator", GLFW.GLFW_KEY_UNKNOWN, KeyMapping.CATEGORY_MISC));
		if (config.pause) keys = ArrayUtils.add(keys, pause = create("pause", GLFW.GLFW_KEY_ESCAPE, KeyMapping.CATEGORY_MISC));
		if (config.toggleGUI) keys = ArrayUtils.add(keys, gui = create("gui", GLFW.GLFW_KEY_F1, KeyMapping.CATEGORY_MISC));
		if (config.toggleDebugInfo) keys = ArrayUtils.add(keys, debugInfo = create("debug_info", GLFW.GLFW_KEY_F3, KeyMapping.CATEGORY_MISC));
		return keys;
	}

	private static KeyMapping create(String name, int key, String category) {
		return new KeyMapping("key.randompatches." + name, key, category);
	}

	public static InputConstants.Key key(KeyMapping mapping) {
		return ((KeyMappingAccessor) mapping).randompatches$key();
	}

	private static boolean matches(KeyMapping mapping, InputConstants.Key key) {
		//#if forge
		return mapping != null && mapping.isActiveAndMatches(key);
		//#else
		return mapping != null && !mapping.isUnbound() && RPKeys.key(mapping).equals(key);
		//#endif
	}

	/** Before the screen gets the key. Returns whether the key was used. */
	public static boolean beforeScreen(InputConstants.Key key) {
		Minecraft minecraft = Minecraft.getInstance();
		Screen screen = minecraft.screen;
		if (screen instanceof KeyBindsScreen && ((KeyBindsScreen) screen).selectedKey != null) return false;
		if (screen instanceof PauseScreen && key.getValue() != GLFW.GLFW_KEY_ESCAPE && matches(pause, key)) {
			screen.onClose();
			return true;
		}
		boolean typing = screen != null && screen.getFocused() instanceof EditBox && ((EditBox) screen.getFocused()).canConsumeInput();
		if (!typing && minecraft.getNarrator().isActive() && matches(narrator, key)) {
			boolean wasOff = minecraft.options.narrator().get() == NarratorStatus.OFF;
			minecraft.options.narrator().set(NarratorStatus.byId(minecraft.options.narrator().get().getId() + 1));
			if (screen instanceof SimpleOptionsSubScreen) ((SimpleOptionsSubScreen) screen).updateNarratorButton();
			if (wasOff && screen != null) screen.narrationEnabled();
		}
		return false;
	}

	/** In the game, or for a key that the screen passes on. */
	public static void pressed(InputConstants.Key key) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.screen != null) return;
		if (matches(gui, key)) minecraft.options.hideGui = !minecraft.options.hideGui;
		if (matches(pause, key)) minecraft.pauseGame(InputConstants.isKeyDown(minecraft.getWindow().getWindow(), GLFW.GLFW_KEY_F3));
	}

	/** @param usedForCombination whether F3 was used together with another key */
	public static void released(InputConstants.Key key, boolean usedForCombination) {
		if (!matches(debugInfo, key) || usedForCombination && key.getValue() == GLFW.GLFW_KEY_F3) return;
		Options options = Minecraft.getInstance().options;
		options.renderDebug = !options.renderDebug;
		options.renderDebugCharts = options.renderDebug && Screen.hasShiftDown();
		options.renderFpsChart = options.renderDebug && Screen.hasAltDown();
	}
}
