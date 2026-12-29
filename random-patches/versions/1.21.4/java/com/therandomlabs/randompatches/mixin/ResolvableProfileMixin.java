package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import com.therandomlabs.randompatches.config.RPConfig.PlayerHeadStackingFixMode;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.world.item.component.ResolvableProfile;

/** Skin data contains a timestamp and a signature, so two heads of a player often differ. */
@Mixin(ResolvableProfile.class)
public abstract class ResolvableProfileMixin {
	@Shadow
	@Final
	private Optional<UUID> id;

	@Shadow
	@Final
	private PropertyMap properties;

	@Inject(method = "equals", at = @At("RETURN"), cancellable = true, remap = false)
	private void randompatches$equals(Object other, CallbackInfoReturnable<Boolean> info) {
		PlayerHeadStackingFixMode mode = RandomPatches.config().miscBugFixes.fixPlayerHeadStacking;
		if (info.getReturnValue() || mode == PlayerHeadStackingFixMode.DISABLED || !(other instanceof ResolvableProfile)) return;
		ResolvableProfile profile = (ResolvableProfile) other;
		if (!id.isPresent() || !id.equals(profile.id())) return;
		if (mode == PlayerHeadStackingFixMode.REQUIRE_SAME_PLAYER) {
			info.setReturnValue(true);
			return;
		}
		String skin = randompatches$skin(properties);
		if (skin != null && skin.equals(randompatches$skin(profile.properties()))) info.setReturnValue(true);
	}

	/** Profiles that are equal now need the same hash code. */
	@Inject(method = "hashCode", at = @At("HEAD"), cancellable = true, remap = false)
	private void randompatches$hashCode(CallbackInfoReturnable<Integer> info) {
		if (id.isPresent()) info.setReturnValue(id.get().hashCode());
	}

	@Unique
	private static String randompatches$skin(PropertyMap properties) {
		try {
			for (Property property : properties.get("textures")) {
				JsonObject json = JsonParser.parseString(new String(Base64.getDecoder().decode(property.value()), StandardCharsets.UTF_8)).getAsJsonObject();
				return json.getAsJsonObject("textures").getAsJsonObject("SKIN").get("url").getAsString();
			}
		} catch (RuntimeException e) {
			// no valid skin
		}
		return null;
	}
}
