package com.therandomlabs.randompatches.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.config.RPConfig;
import com.therandomlabs.randompatches.mixin.client.keybindings.KeyMappingAccessor;
import com.therandomlabs.randompatches.mixin.client.keybindings.KeyboardHandlerAccessor;
import java.util.Arrays;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.NarratorStatus;
import net.minecraft.client.Options;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.SimpleOptionsSubScreen;

import java.util.function.Predicate;

/** The additional key mappings. */
public enum ExtraKeys {
	SECONDARY_SPRINT("secondary_sprint", InputConstants.KEY_W, KeyMapping.CATEGORY_MOVEMENT, config -> config.secondarySprint),
	DISMOUNT("dismount", InputConstants.KEY_LSHIFT, KeyMapping.CATEGORY_GAMEPLAY, config -> config.dismount),
	NARRATOR("narrator", InputConstants.UNKNOWN.getValue(), KeyMapping.CATEGORY_MISC, config -> config.toggleNarrator),
	PAUSE("pause", InputConstants.KEY_ESCAPE, KeyMapping.CATEGORY_MISC, config -> config.pause),
	GUI("gui", InputConstants.KEY_F1, KeyMapping.CATEGORY_MISC, config -> config.toggleGUI),
	DEBUG_INFO("debug_info", InputConstants.KEY_F3, KeyMapping.CATEGORY_MISC, config -> config.toggleDebugInfo);

	/** Null if it was switched off when the game was started. */
	public final KeyMapping mapping;

	ExtraKeys(String name, int key, String category, Predicate<RPConfig.KeyBindings> enabled) {
		// The mappings only work together with the mixins
		boolean create = enabled.test(RandomPatches.config().keyBindings);
		for (String mixin : new String[] {"Options", "KeyMapping", "LocalPlayer", "KeyboardHandler"}) create &= RandomPatches.config().isMixinEnabled(mixin);
		mapping = create ? new KeyMapping("key.randompatches." + name, key, category) : null;
	}

	public static KeyMapping[] enabled() {
		return Arrays.stream(values()).filter(ExtraKeys::active).map(key -> key.mapping).toArray(KeyMapping[]::new);
	}

	private static InputConstants.Key keyOf(KeyMapping mapping) {
		return ((KeyMappingAccessor) mapping).randompatches$key();
	}

	public boolean active() {
		return mapping != null;
	}

	public boolean matches(InputConstants.Key key) {
		return active() && !mapping.isUnbound() && keyOf(mapping).equals(key);
	}

	/** Presses or releases all mappings of a key, if one of the new ones uses it. */
	public static boolean set(InputConstants.Key key, boolean down) {
		boolean used = false;
		for (ExtraKeys extra : values()) used |= extra.matches(key);
		if (!used) return false;
		for (KeyMapping mapping : KeyMappingAccessor.randompatches$all().values()) {
			if (keyOf(mapping).equals(key)) mapping.setDown(down);
		}
		return true;
	}

	public static boolean mayShareKey(KeyMapping first, KeyMapping second) {
		Options options = Minecraft.getInstance().options;
		return options != null && (pair(first, second, SECONDARY_SPRINT, options.keyUp) || pair(first, second, DISMOUNT, options.keyShift));
	}

	private static boolean pair(KeyMapping first, KeyMapping second, ExtraKeys extra, KeyMapping vanilla) {
		return extra.active() && (first == extra.mapping && second == vanilla || first == vanilla && second == extra.mapping);
	}

	/** On the same key as "forward" it only allows double-tapping; on its own key, it works like the normal sprint key. */
	public static boolean isSecondarySprintHeld() {
		return SECONDARY_SPRINT.active() && SECONDARY_SPRINT.mapping.isDown() && !keyOf(SECONDARY_SPRINT.mapping).equals(keyOf(Minecraft.getInstance().options.keyUp));
	}

	public static void narrator(InputConstants.Key key) {
		if (!NARRATOR.matches(key) || !NarratorChatListener.INSTANCE.isActive()) return;
		Minecraft minecraft = Minecraft.getInstance();
		Screen screen = minecraft.screen;
		if (screen != null && screen.getFocused() instanceof EditBox && ((EditBox) screen.getFocused()).canConsumeInput()) return;
		boolean wasOff = minecraft.options.narratorStatus == NarratorStatus.OFF;
		minecraft.options.narratorStatus = NarratorStatus.byId(minecraft.options.narratorStatus.getId() + 1);
		NarratorChatListener.INSTANCE.updateNarratorStatus(minecraft.options.narratorStatus);
		if (screen instanceof SimpleOptionsSubScreen) ((SimpleOptionsSubScreen) screen).updateNarratorButton();
		if (wasOff && screen != null) screen.narrationEnabled();
	}

	/** @param action 0 = released, 1 = pressed, 2 = repeated */
	public static void inGame(InputConstants.Key key, int action) {
		Minecraft minecraft = Minecraft.getInstance();
		if (action == 0 && DEBUG_INFO.matches(key)) {
			KeyboardHandlerAccessor keyboard = (KeyboardHandlerAccessor) minecraft.keyboardHandler;
			if (key.getType() == InputConstants.Type.KEYSYM && key.getValue() == InputConstants.KEY_F3 && keyboard.randompatches$handledDebugKey()) {
				keyboard.randompatches$setHandledDebugKey(false); // F3 was used for a combination
			} else {
				Options options = minecraft.options;
				options.renderDebug = !options.renderDebug;
				options.renderDebugCharts = options.renderDebug && Screen.hasShiftDown();
				options.renderFpsChart = options.renderDebug && Screen.hasAltDown();
			}
		}
		if (action != 1 || minecraft.screen != null) return;
		if (GUI.matches(key)) minecraft.options.hideGui = !minecraft.options.hideGui;
		if (PAUSE.matches(key)) minecraft.pauseGame(InputConstants.isKeyDown(minecraft.getWindow().getWindow(), InputConstants.KEY_F3));
	}
}
