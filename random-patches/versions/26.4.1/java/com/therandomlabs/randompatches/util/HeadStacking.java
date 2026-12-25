package com.therandomlabs.randompatches.util;

import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.config.RPConfig.PlayerHeadStackingFixMode;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import net.minecraft.util.Util;
import net.minecraft.world.item.component.ResolvableProfile;

public final class HeadStacking {
	private HeadStacking() {}

	public static boolean same(ResolvableProfile a, ResolvableProfile b) {
		PlayerHeadStackingFixMode mode = RandomPatches.config().miscBugFixes.fixPlayerHeadStacking;
		if (mode == PlayerHeadStackingFixMode.DISABLED || !a.skinPatch().equals(b.skinPatch())) return false;
		GameProfile first = a.partialProfile(), second = b.partialProfile();
		if (first.id().equals(Util.NIL_UUID) || !first.id().equals(second.id()) || !first.name().equals(second.name())) return false;
		if (mode == PlayerHeadStackingFixMode.REQUIRE_SAME_PLAYER) return true;
		String url = skinUrl(first);
		return url != null && url.equals(skinUrl(second));
	}

	private static String skinUrl(GameProfile profile) {
		for (Property property : profile.properties().get("textures")) {
			try {
				String json = new String(Base64.getDecoder().decode(property.value()), StandardCharsets.UTF_8);
				return JsonParser.parseString(json).getAsJsonObject().getAsJsonObject("textures").getAsJsonObject("SKIN").get("url").getAsString();
			} catch (RuntimeException e) {
				return null; // not a valid texture property
			}
		}
		return null;
	}
}
