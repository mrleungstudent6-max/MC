package com.therandomlabs.randompatches.client;

import com.therandomlabs.randompatches.RandomPatches;
import java.io.InputStream;
import java.net.URI;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;

/** Capes for the contributors of the original mod; the list is downloaded when the first player is drawn. */
public final class ContributorCapes {
	private static final URI LIST = URI.create("https://raw.githubusercontent.com/TheRandomLabs/RandomPatches/misc/contributors.txt");
	private static final ClientAsset.Texture CAPE = new ClientAsset.ResourceTexture(
			Identifier.fromNamespaceAndPath(RandomPatches.MOD_ID, "contributor_cape"));
	private static volatile Set<String> contributors = Set.of();
	private static boolean requested;

	private ContributorCapes() {}

	public static boolean has(UUID player) {
		if (!RandomPatches.config().client.contributorCapes) return false;
		if (!requested) {
			requested = true;
			Thread thread = new Thread(ContributorCapes::download, "RandomPatches contributor list");
			thread.setDaemon(true);
			thread.start();
		}
		return !contributors.isEmpty() && contributors.contains(player.toString());
	}

	public static PlayerSkin add(PlayerSkin skin) {
		return new PlayerSkin(skin.body(), CAPE, skin.elytra() == null ? CAPE : skin.elytra(), skin.model(), skin.secure());
	}

	private static void download() {
		try {
			URLConnection connection = LIST.toURL().openConnection();
			connection.setConnectTimeout(10000);
			connection.setReadTimeout(10000);
			try (InputStream stream = connection.getInputStream()) {
				contributors = new String(stream.readAllBytes(), StandardCharsets.UTF_8).lines().map(String::trim).filter(line -> !line.isEmpty()).collect(Collectors.toSet());
			}
		} catch (Exception e) {
			RandomPatches.logger.warn("Could not download the contributor list: {}", e.toString());
		}
	}
}
