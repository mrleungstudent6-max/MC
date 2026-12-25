package com.therandomlabs.randompatches.util;

import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.therandomlabs.randompatches.config.RPConfig.PlayerHeadStackingFixMode;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;

/** The texture property of a profile contains a timestamp, so heads of the same player often differ. */
public final class PlayerHeads {
	private PlayerHeads() {}

	public static boolean same(ItemStack a, ItemStack b, PlayerHeadStackingFixMode mode) {
		ResolvableProfile first = a.get(DataComponents.PROFILE), second = b.get(DataComponents.PROFILE);
		if (first == null || second == null || first.equals(second) || !first.skinPatch().equals(second.skinPatch())) return false;
		GameProfile profile = first.partialProfile(), other = second.partialProfile();
		if (!profile.id().equals(other.id()) || !profile.name().equals(other.name())) return false;
		if (mode == PlayerHeadStackingFixMode.REQUIRE_SAME_PLAYER_AND_TEXTURE_URL) {
			String url = skinUrl(profile);
			if (url == null || !url.equals(skinUrl(other))) return false;
		}
		// Everything else has to be equal
		ItemStack copy = a.copy();
		copy.set(DataComponents.PROFILE, second);
		return copy.getComponents().equals(b.getComponents());
	}

	private static String skinUrl(GameProfile profile) {
		for (Property property : profile.properties().get("textures")) {
			try {
				String json = new String(Base64.getDecoder().decode(property.value()), StandardCharsets.UTF_8);
				return JsonParser.parseString(json).getAsJsonObject().getAsJsonObject("textures").getAsJsonObject("SKIN").get("url").getAsString();
			} catch (RuntimeException e) {
				return null; // a broken head never equals another one
			}
		}
		return null;
	}
}
