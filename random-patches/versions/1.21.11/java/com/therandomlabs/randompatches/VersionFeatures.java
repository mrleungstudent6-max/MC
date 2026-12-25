package com.therandomlabs.randompatches;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** What is special about this Minecraft version. */
public final class VersionFeatures {
	/** Options (field names in RPConfig) that do nothing in this version, so the config screen hides them. */
	public static final Set<String> UNSUPPORTED = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
			// Fixed or no longer in Minecraft, see NOTES.md
			"fixEndPortalsOnlyRenderingFromAbove", "fixVillagerRobeTextures", "fixInvisiblePlayerModel",
			"toggleGUI", "toggleDebugInfo", "doubleTapSprintingWhileFlying",
			"removeGlowingEffectFromPotions", "fixBoatFallDamage", "fixRecipeBookNotMovingIngredientsWithTags"
	)));

	private VersionFeatures() {}

	/** Called on the client after the config was changed on the config screen. */
	public static void onConfigChanged() {
		com.therandomlabs.randompatches.client.ClientHandler.onConfigChanged();
	}
}
