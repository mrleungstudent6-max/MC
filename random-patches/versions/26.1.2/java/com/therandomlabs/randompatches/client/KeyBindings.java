package com.therandomlabs.randompatches.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.therandomlabs.randompatches.RandomPatches;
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
import net.minecraft.client.input.KeyEvent;

/** Additional keys. Toggling the GUI and the debug screen is already configurable in this version. */
public final class KeyBindings {
	public static final KeyMapping SECONDARY_SPRINT = new KeyMapping("key.randompatches.secondary_sprint", InputConstants.KEY_W, KeyMapping.Category.MOVEMENT);
	public static final KeyMapping DISMOUNT = new KeyMapping("key.randompatches.dismount", InputConstants.KEY_LSHIFT, KeyMapping.Category.GAMEPLAY);
	/** While it is not bound, the normal Ctrl + B works. */
	public static final KeyMapping NARRATOR = new KeyMapping("key.randompatches.narrator", InputConstants.UNKNOWN.getValue(), KeyMapping.Category.MISC);
	public static final KeyMapping PAUSE = new KeyMapping("key.randompatches.pause", InputConstants.KEY_ESCAPE, KeyMapping.Category.MISC);

	// Fixed at startup, because the keys are only added then
	private static final boolean SPRINT_ENABLED = RandomPatches.config().keyBindings.secondarySprint;
	private static final boolean DISMOUNT_ENABLED = RandomPatches.config().keyBindings.dismount;
	private static final boolean NARRATOR_ENABLED = RandomPatches.config().keyBindings.toggleNarrator;
	private static final boolean PAUSE_ENABLED = RandomPatches.config().keyBindings.pause;

	private KeyBindings() {}

	public static KeyMapping[] addTo(KeyMapping[] keys) {
		List<KeyMapping> result = new ArrayList<>(Arrays.asList(keys));
		if (SPRINT_ENABLED && !result.contains(SECONDARY_SPRINT)) result.add(SECONDARY_SPRINT);
		if (DISMOUNT_ENABLED && !result.contains(DISMOUNT)) result.add(DISMOUNT);
		if (NARRATOR_ENABLED && !result.contains(NARRATOR)) result.add(NARRATOR);
		if (PAUSE_ENABLED && !result.contains(PAUSE)) result.add(PAUSE);
		return result.toArray(new KeyMapping[0]);
	}

	/** Whether tapping forward twice may start sprinting. */
	public static boolean allowsDoubleTap() {
		return !SPRINT_ENABLED || SECONDARY_SPRINT.isDown();
	}

	/** On the same key as forward it is only for double-tapping, otherwise it works like the sprint key. */
	public static boolean isSecondarySprintDown() {
		return SPRINT_ENABLED && SECONDARY_SPRINT.isDown() && !SECONDARY_SPRINT.saveString().equals(Minecraft.getInstance().options.keyUp.saveString());
	}

	/** The sneak key as it is sent to the server. */
	public static boolean sneak(boolean sneak) {
		Minecraft minecraft = Minecraft.getInstance();
		return DISMOUNT_ENABLED && minecraft.player != null && minecraft.player.isPassenger() ? DISMOUNT.isDown() : sneak;
	}

	public static KeyMapping dismountKey(KeyMapping sneak) {
		return DISMOUNT_ENABLED ? DISMOUNT : sneak;
	}

	/** Pairs that are meant to share a key. */
	public static boolean mayShare(KeyMapping a, KeyMapping b) {
		Options options = Minecraft.getInstance().options;
		if (options == null) return false;
		return pair(a, b, SECONDARY_SPRINT, options.keyUp) || pair(a, b, DISMOUNT, options.keyShift);
	}

	private static boolean pair(KeyMapping a, KeyMapping b, KeyMapping c, KeyMapping d) {
		return a == c && b == d || a == d && b == c;
	}

	/** Replaces the check for the Escape key that pauses the game. */
	public static boolean isPause(KeyEvent event) {
		return PAUSE_ENABLED ? PAUSE.matches(event) : event.isEscape();
	}

	public static boolean replacesNarratorHotkey() {
		return NARRATOR_ENABLED && !NARRATOR.isUnbound();
	}

	/** A key was pressed. Returns whether it was used. */
	public static boolean keyPressed(KeyEvent event) {
		Minecraft minecraft = Minecraft.getInstance();
		Screen screen = minecraft.screen;
		if (NARRATOR_ENABLED && NARRATOR.matches(event) && !(screen != null && screen.getFocused() instanceof EditBox box && box.canConsumeInput())) toggleNarrator();
		if (PAUSE_ENABLED && !event.isEscape() && screen instanceof PauseScreen && PAUSE.matches(event)) {
			screen.onClose();
			return true;
		}
		return false;
	}

	/** A mouse button was pressed in the game. */
	public static void mousePressed(InputConstants.Key button) {
		String name = button.getName();
		if (NARRATOR_ENABLED && NARRATOR.saveString().equals(name)) toggleNarrator();
		if (PAUSE_ENABLED && PAUSE.saveString().equals(name)) Minecraft.getInstance().pauseGame(false);
	}

	private static void toggleNarrator() {
		Minecraft minecraft = Minecraft.getInstance();
		if (!minecraft.getNarrator().isActive()) return;
		Options options = minecraft.options;
		boolean wasDisabled = options.narrator().get() == NarratorStatus.OFF;
		options.narrator().set(NarratorStatus.byId(options.narrator().get().getId() + 1));
		options.save();
		if (minecraft.screen != null) minecraft.screen.updateNarratorStatus(wasDisabled);
	}
}
