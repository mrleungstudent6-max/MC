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
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;

/** The mapping is null if its option was off when the game started. */
public final class RPKeyMappings {
	public static final KeyMapping SECONDARY_SPRINT, DISMOUNT, NARRATOR, PAUSE;

	static {
		RPConfig.KeyBindings config = RandomPatches.config().keyBindings;
		SECONDARY_SPRINT = config.secondarySprint ? new KeyMapping("key.randompatches.secondary_sprint", InputConstants.KEY_W, KeyMapping.Category.MOVEMENT) : null;
		DISMOUNT = config.dismount ? new KeyMapping("key.randompatches.dismount", InputConstants.KEY_LSHIFT, KeyMapping.Category.GAMEPLAY) : null;
		// Unbound: Ctrl + B, as in vanilla
		NARRATOR = config.toggleNarrator ? new KeyMapping("key.randompatches.narrator", InputConstants.UNKNOWN.getValue(), KeyMapping.Category.MISC) : null;
		PAUSE = config.pause ? new KeyMapping("key.randompatches.pause", InputConstants.KEY_ESCAPE, KeyMapping.Category.MISC) : null;
	}

	private RPKeyMappings() {}

	public static KeyMapping[] addTo(KeyMapping[] mappings) {
		List<KeyMapping> all = new ArrayList<>(Arrays.asList(mappings));
		for (KeyMapping mapping : new KeyMapping[] {SECONDARY_SPRINT, DISMOUNT, NARRATOR, PAUSE}) if (mapping != null) all.add(mapping);
		return all.toArray(new KeyMapping[0]);
	}

	/** Keys that are meant to be the same by default. */
	public static boolean mayShareKey(KeyMapping a, KeyMapping b) {
		if (Minecraft.getInstance().options == null) return false;
		KeyMapping up = Minecraft.getInstance().options.keyUp, shift = Minecraft.getInstance().options.keyShift;
		return isPair(a, b, SECONDARY_SPRINT, up) || isPair(a, b, DISMOUNT, shift);
	}

	private static boolean isPair(KeyMapping a, KeyMapping b, KeyMapping own, KeyMapping vanilla) {
		return own != null && (a == own && b == vanilla || a == vanilla && b == own);
	}

	public static void toggleNarrator() {
		Minecraft minecraft = Minecraft.getInstance();
		if (!minecraft.getNarrator().isActive()) return;
		boolean wasDisabled = minecraft.options.narrator().get() == NarratorStatus.OFF;
		minecraft.options.narrator().set(NarratorStatus.byId(minecraft.options.narrator().get().getId() + 1));
		minecraft.options.save();
		Screen screen = minecraft.gui.screen();
		if (screen != null) screen.updateNarratorStatus(wasDisabled);
	}

	/** Returns whether the pause menu was open. */
	public static boolean closePauseMenu() {
		if (!(Minecraft.getInstance().gui.screen() instanceof PauseScreen screen)) return false;
		screen.onClose();
		return true;
	}
}
