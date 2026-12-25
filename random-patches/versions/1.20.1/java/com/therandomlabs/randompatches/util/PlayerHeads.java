package com.therandomlabs.randompatches.util;

import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.config.RPConfig.PlayerHeadStackingFixMode;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Heads of the same player often differ only in the signature or timestamp of the skin. */
public final class PlayerHeads {
	private static final String OWNER = "SkullOwner";

	private PlayerHeads() {}

	public static boolean canStack(ItemStack a, ItemStack b) {
		if (!a.is(Items.PLAYER_HEAD) || !b.is(Items.PLAYER_HEAD)) return false;
		PlayerHeadStackingFixMode mode = RandomPatches.config().miscBugFixes.fixPlayerHeadStacking;
		if (mode == PlayerHeadStackingFixMode.DISABLED) return false;
		CompoundTag tagA = a.getTag(), tagB = b.getTag();
		if (tagA == null || tagB == null || !tagA.contains(OWNER, Tag.TAG_COMPOUND) || !tagB.contains(OWNER, Tag.TAG_COMPOUND)) return false;
		GameProfile ownerA = NbtUtils.readGameProfile(tagA.getCompound(OWNER)), ownerB = NbtUtils.readGameProfile(tagB.getCompound(OWNER));
		if (ownerA == null || !ownerA.equals(ownerB)) return false;
		if (mode == PlayerHeadStackingFixMode.REQUIRE_SAME_PLAYER_AND_TEXTURE_URL) {
			String skin = skinUrl(ownerA);
			if (skin == null || !skin.equals(skinUrl(ownerB))) return false;
		}
		// Everything else (name, lore, ...) still has to be the same
		CompoundTag restA = tagA.copy(), restB = tagB.copy();
		restA.remove(OWNER);
		restB.remove(OWNER);
		return restA.equals(restB);
	}

	private static String skinUrl(GameProfile profile) {
		for (Property property : profile.getProperties().get("textures")) {
			try {
				String json = new String(Base64.getDecoder().decode(property.getValue()), StandardCharsets.UTF_8);
				return JsonParser.parseString(json).getAsJsonObject().getAsJsonObject("textures").getAsJsonObject("SKIN").get("url").getAsString();
			} catch (RuntimeException e) {
				return null; // broken data, or no skin
			}
		}
		return null;
	}
}
