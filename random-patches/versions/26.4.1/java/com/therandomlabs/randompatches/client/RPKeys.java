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

/** The additional key bindings. Null if they are switched off; changing that needs a restart. */
public final class RPKeys {
	public static final KeyMapping SECONDARY_SPRINT, DISMOUNT, NARRATOR, PAUSE;

	static {
		RPConfig.KeyBindings config = RandomPatches.config().keyBindings;
		SECONDARY_SPRINT = config.secondarySprint ? key("secondary_sprint", InputConstants.KEY_W, KeyMapping.Category.MOVEMENT) : null;
		DISMOUNT = config.dismount ? key("dismount", InputConstants.KEY_LSHIFT, KeyMapping.Category.GAMEPLAY) : null;
		NARRATOR = config.toggleNarrator ? key("narrator", InputConstants.UNKNOWN.getValue(), KeyMapping.Category.MISC) : null;
		PAUSE = config.pause ? key("pause", InputConstants.KEY_ESCAPE, KeyMapping.Category.MISC) : null;
	}

	private RPKeys() {}

	private static KeyMapping key(String name, int key, KeyMapping.Category category) {
		return new KeyMapping("key.randompatches." + name, key, category);
	}

	public static KeyMapping[] add(KeyMapping[] keys) {
		List<KeyMapping> all = new ArrayList<>(Arrays.asList(keys));
		for (KeyMapping key : new KeyMapping[] {SECONDARY_SPRINT, DISMOUNT, NARRATOR, PAUSE}) if (key != null && !all.contains(key)) all.add(key);
		return all.toArray(new KeyMapping[0]);
	}

	/** These have the same key by default, which is not a conflict. */
	public static boolean mayShareKey(KeyMapping a, KeyMapping b) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft == null || minecraft.options == null) return false;
		return isPair(a, b, minecraft.options.keyUp, SECONDARY_SPRINT) || isPair(a, b, minecraft.options.keyShift, DISMOUNT);
	}

	private static boolean isPair(KeyMapping a, KeyMapping b, KeyMapping vanilla, KeyMapping added) {
		return added != null && (a == vanilla && b == added || a == added && b == vanilla);
	}

	public static void handleClicks(Minecraft minecraft) {
		if (NARRATOR != null) while (NARRATOR.consumeClick()) {
			if (!minecraft.getNarrator().isActive()) continue;
			minecraft.options.narrator().set(NarratorStatus.byId(minecraft.options.narrator().get().getId() + 1));
			minecraft.options.save();
		}
		if (PAUSE != null) while (PAUSE.consumeClick()) {
			// Keys of the keyboard are handled by KeyboardHandlerMixin
			if (PAUSE.saveString().startsWith("key.mouse")) minecraft.pauseGame(false);
		}
	}
}
