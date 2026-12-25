package com.therandomlabs.randompatches;

import java.util.Set;
import net.minecraft.client.Minecraft;

/** What is special about Minecraft 26.3. The reasons are in NOTES.md. */
public final class VersionFeatures {
	/** Options (field names in RPConfig) that do nothing in this version, so the config screen hides them. */
	public static final Set<String> UNSUPPORTED = Set.of(
			"fixWaterInCauldronsRenderingAsOpaque", "fixEndPortalsOnlyRenderingFromAbove", "fixVillagerRobeTextures", "fixInvisiblePlayerModel",
			"toggleGUI", "toggleDebugInfo", "doubleTapSprintingWhileFlying",
			"removeGlowingEffectFromPotions", "fixRecipeBookNotMovingIngredientsWithTags", "disableDataFixerUpper");

	private VersionFeatures() {}

	/** Called on the client after the config was changed on the config screen. */
	public static void onConfigChanged() {
		Minecraft.getInstance().updateTitle();
	}
}
