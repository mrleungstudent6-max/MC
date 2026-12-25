package com.therandomlabs.randompatches.util;

import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.config.RPConfig;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import net.minecraft.util.Util;
import net.minecraft.world.item.component.ResolvableProfile;

/** Whether two player heads are the same although their profiles are not quite equal. */
public final class HeadStacking {
	private HeadStacking() {}

	public static boolean same(ResolvableProfile a, ResolvableProfile b) {
		RPConfig.PlayerHeadStackingFixMode mode = RandomPatches.config().miscBugFixes.fixPlayerHeadStacking;
		GameProfile first = a.partialProfile(), second = b.partialProfile();
		if (mode == RPConfig.PlayerHeadStackingFixMode.DISABLED || first.id().equals(Util.NIL_UUID) || !first.id().equals(second.id())
				|| !first.name().equals(second.name()) || !a.skinPatch().equals(b.skinPatch())) return false;
		if (mode == RPConfig.PlayerHeadStackingFixMode.REQUIRE_SAME_PLAYER) return true;
		String skin = skinUrl(first);
		return skin != null && skin.equals(skinUrl(second));
	}

	private static String skinUrl(GameProfile profile) {
		for (Property property : profile.properties().get("textures")) {
			try {
				return JsonParser.parseString(new String(Base64.getDecoder().decode(property.value()), StandardCharsets.UTF_8)).getAsJsonObject()
						.getAsJsonObject("textures").getAsJsonObject("SKIN").get("url").getAsString();
			} catch (RuntimeException e) {
				return null; // no skin, or not valid
			}
		}
		return null;
	}
}
