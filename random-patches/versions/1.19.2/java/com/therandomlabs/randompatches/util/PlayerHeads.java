package com.therandomlabs.randompatches.util;

import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

/** Compares the item data of player heads. The skin data contains a time, so that it differs between two heads of a player. */
public final class PlayerHeads {
	private static final String OWNER = "SkullOwner";

	private PlayerHeads() {}

	/** Whether the tags are equal except for unimportant differences of the owner. */
	public static boolean same(Map<String, Tag> first, Map<String, Tag> second, boolean ignoreTexture) {
		if (first.size() != second.size() || !(first.get(OWNER) instanceof CompoundTag) || !(second.get(OWNER) instanceof CompoundTag)) return false;
		for (Map.Entry<String, Tag> entry : first.entrySet()) {
			if (!entry.getKey().equals(OWNER) && !entry.getValue().equals(second.get(entry.getKey()))) return false;
		}
		CompoundTag owner1 = (CompoundTag) first.get(OWNER), owner2 = (CompoundTag) second.get(OWNER);
		if (!owner1.hasUUID("Id") || !owner2.hasUUID("Id") || !owner1.getUUID("Id").equals(owner2.getUUID("Id"))) return false;
		if (ignoreTexture) return true;
		String texture = texture(owner1);
		return texture != null && texture.equals(texture(owner2));
	}

	private static String texture(CompoundTag owner) {
		try {
			String value = owner.getCompound("Properties").getList("textures", Tag.TAG_COMPOUND).getCompound(0).getString("Value");
			String json = new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
			return JsonParser.parseString(json).getAsJsonObject().getAsJsonObject("textures").getAsJsonObject("SKIN").get("url").getAsString();
		} catch (RuntimeException e) {
			return null; // no or broken skin data
		}
	}
}
