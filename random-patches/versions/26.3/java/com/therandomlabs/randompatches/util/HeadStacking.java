package com.therandomlabs.randompatches.util;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.config.RPConfig;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Objects;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;

/** Heads of the same player often differ only in the timestamp or signature of the skin. */
public final class HeadStacking {
	private HeadStacking() {}

	public static boolean canStack(ItemStack a, ItemStack b) {
		RPConfig.PlayerHeadStackingFixMode mode = RandomPatches.config().miscBugFixes.fixPlayerHeadStacking;
		if (mode == RPConfig.PlayerHeadStackingFixMode.DISABLED) return false;
		ResolvableProfile profileA = a.get(DataComponents.PROFILE), profileB = b.get(DataComponents.PROFILE);
		if (profileA == null || profileB == null) return false;
		GameProfile playerA = profileA.partialProfile(), playerB = profileB.partialProfile();
		if (!Objects.equals(playerA.id(), playerB.id()) || !Objects.equals(playerA.name(), playerB.name())) return false;
		if (mode == RPConfig.PlayerHeadStackingFixMode.REQUIRE_SAME_PLAYER_AND_TEXTURE_URL) {
			String skin = skinUrl(playerA);
			if (skin == null || !skin.equals(skinUrl(playerB))) return false;
		}
		// Everything else (name, lore...) has to be equal
		ItemStack restA = a.copy(), restB = b.copy();
		restA.remove(DataComponents.PROFILE);
		restB.remove(DataComponents.PROFILE);
		return Objects.equals(restA.getComponents(), restB.getComponents());
	}

	private static String skinUrl(GameProfile profile) {
		for (Property property : profile.properties().get("textures")) {
			try {
				JsonObject json = JsonParser.parseString(new String(Base64.getDecoder().decode(property.value()), StandardCharsets.UTF_8)).getAsJsonObject();
				return json.getAsJsonObject("textures").getAsJsonObject("SKIN").get("url").getAsString();
			} catch (RuntimeException e) {
				return null; // broken data from a command or a server
			}
		}
		return null;
	}
}
