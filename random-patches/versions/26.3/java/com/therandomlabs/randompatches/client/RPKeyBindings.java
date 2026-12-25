package com.therandomlabs.randompatches.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.config.RPConfig;
import net.minecraft.client.NarratorStatus;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.narration.NarrationTrigger;
import net.minecraft.client.gui.screens.PauseScreen;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;

/** The key bindings added by the mod. */
public final class RPKeyBindings {
	public static final KeyMapping SECONDARY_SPRINT = new KeyMapping("key.randompatches.secondary_sprint", InputConstants.KEY_W, KeyMapping.Category.MOVEMENT);
	public static final KeyMapping DISMOUNT = new KeyMapping("key.randompatches.dismount", InputConstants.KEY_LSHIFT, KeyMapping.Category.GAMEPLAY);
	/** While it is not bound, Ctrl + B works as usual. */
	public static final KeyMapping TOGGLE_NARRATOR = new KeyMapping("key.randompatches.narrator", InputConstants.UNKNOWN.getValue(), KeyMapping.Category.MISC);
	public static final KeyMapping PAUSE = new KeyMapping("key.randompatches.pause", InputConstants.KEY_ESCAPE, KeyMapping.Category.MISC);

	private RPKeyBindings() {}

	/** Adds the enabled ones that are missing. */
	public static KeyMapping[] addTo(KeyMapping[] keys) {
		RPConfig.KeyBindings config = RandomPatches.config().keyBindings;
		List<KeyMapping> result = new ArrayList<>(Arrays.asList(keys));
		if (config.secondarySprint && !result.contains(SECONDARY_SPRINT)) result.add(SECONDARY_SPRINT);
		if (config.dismount && !result.contains(DISMOUNT)) result.add(DISMOUNT);
		if (config.toggleNarrator && !result.contains(TOGGLE_NARRATOR)) result.add(TOGGLE_NARRATOR);
		if (config.pause && !result.contains(PAUSE)) result.add(PAUSE);
		return result.toArray(new KeyMapping[0]);
	}

	/** If the secondary key is the forward key (the default), it only allows sprinting by double tap. */
	public static boolean sprintsWithSecondaryKey(KeyMapping key) {
		Options options = Minecraft.getInstance().options;
		return options != null && key == options.keySprint && RandomPatches.config().keyBindings.secondarySprint
				&& !SECONDARY_SPRINT.saveString().equals(options.keyUp.saveString()) && SECONDARY_SPRINT.isDown();
	}

	/** Pairs that are meant to use the same key are not shown as a conflict. */
	public static boolean mayShareKey(KeyMapping a, KeyMapping b) {
		Options options = Minecraft.getInstance().options;
		return options != null && (isPair(a, b, options.keyUp, SECONDARY_SPRINT) || isPair(a, b, options.keyShift, DISMOUNT));
	}

	private static boolean isPair(KeyMapping a, KeyMapping b, KeyMapping first, KeyMapping second) {
		return a == first && b == second || a == second && b == first;
	}

	/** Closes the pause menu if it is open. */
	public static boolean unpause() {
		Screen screen = Minecraft.getInstance().gui.screen();
		if (!(screen instanceof PauseScreen) || !RandomPatches.config().keyBindings.pause) return false;
		screen.onClose();
		return true;
	}

	/** Returns whether the click was used. */
	public static boolean mousePressed(InputConstants.Key button) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.gui.overlay() != null) return false;
		RPConfig.KeyBindings config = RandomPatches.config().keyBindings;
		if (config.toggleNarrator && TOGGLE_NARRATOR.matches(button)) {
			Screen screen = minecraft.gui.screen();
			if (screen != null && screen.getFocused() instanceof EditBox box && box.canConsumeInput()) return false;
			toggleNarrator();
			return true;
		}
		if (!config.pause || !PAUSE.matches(button)) return false;
		if (unpause()) return true;
		if (minecraft.gui.screen() != null || minecraft.level == null) return false;
		minecraft.pauseGame(false);
		return true;
	}

	/** Same as Ctrl + B in vanilla. */
	public static void toggleNarrator() {
		Minecraft minecraft = Minecraft.getInstance();
		if (!minecraft.getNarrator().isActive()) return;
		OptionInstance<NarratorStatus> option = minecraft.options.narrator();
		boolean wasDisabled = option.get() == NarratorStatus.OFF;
		option.set(NarratorStatus.byId(option.get().getId() + 1));
		minecraft.options.save();
		Screen screen = minecraft.gui.screen();
		if (screen != null) screen.updateNarratorStatus(wasDisabled, NarrationTrigger.KEYBOARD);
	}
}
