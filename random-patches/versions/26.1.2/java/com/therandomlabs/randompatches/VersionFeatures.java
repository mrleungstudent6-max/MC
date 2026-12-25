package com.therandomlabs.randompatches;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** What is special about this Minecraft version. */
public final class VersionFeatures {
	/** Options (field names in RPConfig) that do nothing in this version, so the config screen hides them. */
	public static final Set<String> UNSUPPORTED = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
			"fixWaterInCauldronsRenderingAsOpaque",
			"fixEndPortalsOnlyRenderingFromAbove",
			"fixVillagerRobeTextures",
			"fixInvisiblePlayerModel",
			"removeGlowingEffectFromPotions",
			"toggleGUI",
			"toggleDebugInfo",
			"doubleTapSprintingWhileFlying",
			"fixBoatFallDamage",
			"fixRecipeBookNotMovingIngredientsWithTags",
			"disableDataFixerUpper"
	)));

	private VersionFeatures() {}

	/** Called on the client after the config was changed on the config screen. */
	public static void onConfigChanged() {
		com.therandomlabs.randompatches.client.WindowIcon.update();
		net.minecraft.client.Minecraft.getInstance().updateTitle();
	}
}
