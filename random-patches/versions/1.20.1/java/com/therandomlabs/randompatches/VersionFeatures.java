package com.therandomlabs.randompatches;

import com.therandomlabs.randompatches.client.WindowIcon;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;

/** What is special about this Minecraft version. */
public final class VersionFeatures {
	/** Options (field names in RPConfig) that do nothing in this version, so the config screen hides them. */
	public static final Set<String> UNSUPPORTED = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
			"fixEndPortalsOnlyRenderingFromAbove", // fixed in 1.17
			"fixVillagerRobeTextures", // fixed in 1.20 or before
			"removeGlowingEffectFromPotions" // potions have no glint any more
	)));

	private VersionFeatures() {}

	/** Called on the client after the config was changed on the config screen. */
	public static void onConfigChanged() {
		Minecraft minecraft = Minecraft.getInstance();
		minecraft.updateTitle();
		WindowIcon.apply();
		if (minecraft.levelRenderer != null) minecraft.levelRenderer.allChanged(); // water in cauldrons
	}
}
