package com.therandomlabs.randompatches.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.config.RPConfig;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.NarratorStatus;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

public final class KeyBindingHandler {
	public static final KeyMapping SECONDARY_SPRINT = new KeyMapping("key.randompatches.secondary_sprint", InputConstants.KEY_W, KeyMapping.Category.MOVEMENT);
	public static final KeyMapping DISMOUNT = new KeyMapping("key.randompatches.dismount", InputConstants.KEY_LSHIFT, KeyMapping.Category.GAMEPLAY);
	public static final KeyMapping NARRATOR = new KeyMapping("key.randompatches.narrator", InputConstants.UNKNOWN.getValue(), KeyMapping.Category.MISC);
	public static final KeyMapping PAUSE = new KeyMapping("key.randompatches.pause", InputConstants.KEY_ESCAPE, KeyMapping.Category.MISC);

	private KeyBindingHandler() {}

	public static KeyMapping[] addTo(KeyMapping[] all) {
		RPConfig.KeyBindings config = RandomPatches.config().keyBindings;
		List<KeyMapping> keys = new ArrayList<>(Arrays.asList(all));
		if (config.secondarySprint) add(keys, SECONDARY_SPRINT);
		if (config.dismount) add(keys, DISMOUNT);
		if (config.toggleNarrator) add(keys, NARRATOR);
		if (config.pause) add(keys, PAUSE);
		return keys.toArray(new KeyMapping[0]);
	}

	private static void add(List<KeyMapping> keys, KeyMapping key) {
		if (!keys.contains(key)) keys.add(key);
	}

	/** On its own key, the secondary sprint key works like the normal one. */
	public static boolean isSprintDownThroughSecondary(KeyMapping key) {
		if (!RandomPatches.config().keyBindings.secondarySprint) return false;
		Minecraft minecraft = Minecraft.getInstance();
		Options options = minecraft == null ? null : minecraft.options;
		return options != null && key == options.keySprint && !SECONDARY_SPRINT.saveString().equals(options.keyUp.saveString()) && SECONDARY_SPRINT.isDown();
	}

	/** Keys that are meant to be the same by default are not shown as a conflict. */
	public static boolean mayShareKey(KeyMapping a, KeyMapping b) {
		Minecraft minecraft = Minecraft.getInstance();
		Options options = minecraft == null ? null : minecraft.options;
		if (options == null) return false;
		return isPair(a, b, options.keyUp, SECONDARY_SPRINT) || isPair(a, b, options.keyShift, DISMOUNT);
	}

	private static boolean isPair(KeyMapping a, KeyMapping b, KeyMapping first, KeyMapping second) {
		return a == first && b == second || a == second && b == first;
	}

	/** Returns whether the key press was used up. */
	public static boolean pressed(Minecraft minecraft, KeyEvent event) {
		if (minecraft.screen instanceof KeyBindsScreen) return false;
		if (NARRATOR.matches(event)) toggleNarrator(minecraft);
		// In the game, the mixin handles the pause key; Escape already closes the menu
		if (!event.isEscape() && PAUSE.matches(event)) return closePauseMenu(minecraft);
		return false;
	}

	public static boolean pressed(Minecraft minecraft, MouseButtonEvent event) {
		if (minecraft.screen instanceof KeyBindsScreen) return false;
		if (NARRATOR.matchesMouse(event)) toggleNarrator(minecraft);
		if (!RandomPatches.config().keyBindings.pause || !PAUSE.matchesMouse(event)) return false;
		if (minecraft.screen == null && minecraft.level != null) {
			minecraft.pauseGame(false);
			return true;
		}
		return closePauseMenu(minecraft);
	}

	private static boolean closePauseMenu(Minecraft minecraft) {
		if (!RandomPatches.config().keyBindings.pause || !(minecraft.screen instanceof PauseScreen screen) || !screen.showsPauseMenu()) return false;
		screen.onClose();
		return true;
	}

	private static void toggleNarrator(Minecraft minecraft) {
		Screen screen = minecraft.screen;
		if (!RandomPatches.config().keyBindings.toggleNarrator || !minecraft.getNarrator().isActive()
				|| screen != null && screen.getFocused() instanceof EditBox box && box.canConsumeInput()) return;
		Options options = minecraft.options;
		boolean wasOff = options.narrator().get() == NarratorStatus.OFF;
		options.narrator().set(NarratorStatus.byId(options.narrator().get().getId() + 1));
		options.save();
		if (screen != null) screen.updateNarratorStatus(wasOff);
	}
}
