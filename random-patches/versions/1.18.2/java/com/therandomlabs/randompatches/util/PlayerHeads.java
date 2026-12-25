package com.therandomlabs.randompatches.util;

import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.config.RPConfig;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;

/** MC-100044: heads of the same player do not stack, because their profiles contain different signatures or dates. */
public final class PlayerHeads {
	private static final String OWNER = "SkullOwner";

	private PlayerHeads() {}

	/** Whether two tags are the same except for irrelevant details of the skull owner. */
	public static boolean equal(Map<String, Tag> first, Map<String, Tag> second) {
		Tag owner1 = first.get(OWNER), owner2 = second.get(OWNER);
		if (!(owner1 instanceof CompoundTag) || !(owner2 instanceof CompoundTag) || !first.keySet().equals(second.keySet())) return false;
		RPConfig.PlayerHeadStackingFixMode mode = RandomPatches.config().miscBugFixes.fixPlayerHeadStacking;
		if (mode == RPConfig.PlayerHeadStackingFixMode.DISABLED) return false;
		for (Map.Entry<String, Tag> entry : first.entrySet()) {
			if (!entry.getKey().equals(OWNER) && !entry.getValue().equals(second.get(entry.getKey()))) return false;
		}
		GameProfile profile1 = NbtUtils.readGameProfile((CompoundTag) owner1), profile2 = NbtUtils.readGameProfile((CompoundTag) owner2);
		if (profile1 == null || !profile1.equals(profile2)) return false;
		if (mode == RPConfig.PlayerHeadStackingFixMode.REQUIRE_SAME_PLAYER) return true;
		String skin = skinUrl(profile1);
		return skin != null && skin.equals(skinUrl(profile2));
	}

	private static String skinUrl(GameProfile profile) {
		try {
			for (Property property : profile.getProperties().get("textures")) {
				String json = new String(Base64.getDecoder().decode(property.getValue()), StandardCharsets.UTF_8);
				return new JsonParser().parse(json).getAsJsonObject().getAsJsonObject("textures").getAsJsonObject("SKIN").get("url").getAsString();
			}
		} catch (RuntimeException e) {
			// Not a valid texture, for example from a command
		}
		return null;
	}
}
