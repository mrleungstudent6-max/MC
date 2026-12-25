package com.therandomlabs.randompatches.client;

import com.therandomlabs.randompatches.RandomPatches;
import java.io.InputStream;
import java.net.URI;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;

/** Capes for contributors of the original mod, from the list in its repository. */
public final class ContributorCapes {
	private static final URI LIST = URI.create("https://raw.githubusercontent.com/TheRandomLabs/RandomPatches/misc/contributors.txt");
	private static final ClientAsset.Texture CAPE = new ClientAsset.ResourceTexture(
			Identifier.fromNamespaceAndPath(RandomPatches.MOD_ID, "contributor_cape"), Identifier.fromNamespaceAndPath(RandomPatches.MOD_ID, "textures/contributor_cape.png"));
	private static volatile Set<UUID> contributors = Set.of();
	private static boolean started;

	private ContributorCapes() {}

	public static boolean isContributor(UUID player) {
		if (!RandomPatches.config().client.contributorCapes) return false;
		if (!started) {
			started = true;
			Thread thread = new Thread(ContributorCapes::download, "RandomPatches contributor list");
			thread.setDaemon(true);
			thread.start();
		}
		return contributors.contains(player);
	}

	public static PlayerSkin withCape(PlayerSkin skin) {
		return new PlayerSkin(skin.body(), CAPE, skin.elytra() == null ? CAPE : skin.elytra(), skin.model(), skin.secure());
	}

	private static void download() {
		try {
			URLConnection connection = LIST.toURL().openConnection();
			connection.setConnectTimeout(10000);
			connection.setReadTimeout(10000);
			Set<UUID> result = new HashSet<>();
			try (InputStream stream = connection.getInputStream()) {
				for (String line : new String(stream.readAllBytes(), StandardCharsets.UTF_8).split("\\R")) {
					try {
						result.add(UUID.fromString(line.trim()));
					} catch (IllegalArgumentException e) {
						// not a UUID
					}
				}
			}
			contributors = result;
		} catch (Exception e) {
			RandomPatches.logger.warn("Could not download the contributor list: {}", e.toString());
		}
	}
}
