package com.therandomlabs.randompatches.util;

import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.config.RPConfig.PlayerHeadStackingFixMode;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;
import net.minecraft.world.item.component.ResolvableProfile;

/** MC-100044: the textures property contains a timestamp, so heads of one player differ. */
public final class PlayerHeads {
	private static final UUID NIL = new UUID(0, 0);

	private PlayerHeads() {}

	private static boolean hasPlayer(ResolvableProfile profile) {
		return RandomPatches.config().miscBugFixes.fixPlayerHeadStacking != PlayerHeadStackingFixMode.DISABLED && !NIL.equals(profile.partialProfile().id());
	}

	/** Null if the normal hash is to be used. */
	public static Integer hash(ResolvableProfile profile) {
		return hasPlayer(profile) ? 31 * profile.partialProfile().id().hashCode() + profile.skinPatch().hashCode() : null;
	}

	public static boolean canStack(ResolvableProfile a, ResolvableProfile b) {
		GameProfile first = a.partialProfile(), second = b.partialProfile();
		if (!hasPlayer(a) || !first.id().equals(second.id()) || !first.name().equals(second.name()) || !a.skinPatch().equals(b.skinPatch())) return false;
		if (RandomPatches.config().miscBugFixes.fixPlayerHeadStacking == PlayerHeadStackingFixMode.REQUIRE_SAME_PLAYER) return true;
		String skin = skinUrl(first);
		return skin != null && skin.equals(skinUrl(second));
	}

	private static String skinUrl(GameProfile profile) {
		for (Property property : profile.properties().get("textures")) {
			try {
				String json = new String(Base64.getDecoder().decode(property.value()), StandardCharsets.UTF_8);
				return JsonParser.parseString(json).getAsJsonObject().getAsJsonObject("textures").getAsJsonObject("SKIN").get("url").getAsString();
			} catch (RuntimeException e) {
				return null;
			}
		}
		return null;
	}
}
