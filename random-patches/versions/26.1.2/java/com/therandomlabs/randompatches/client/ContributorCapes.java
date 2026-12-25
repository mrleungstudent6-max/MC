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

/** Gives contributors of the original mod a cape, if they have none. */
public final class ContributorCapes {
	private static final URI LIST = URI.create("https://raw.githubusercontent.com/TheRandomLabs/RandomPatches/misc/contributors.txt");
	private static final ClientAsset.Texture CAPE = new ClientAsset.ResourceTexture(Identifier.fromNamespaceAndPath(RandomPatches.MOD_ID, "contributor_cape"));
	private static volatile Set<String> contributors = Set.of();
	private static boolean downloading;

	private ContributorCapes() {}

	public static PlayerSkin apply(UUID player, PlayerSkin skin) {
		if (!RandomPatches.config().client.contributorCapes) return skin;
		if (!downloading) {
			downloading = true;
			Thread thread = new Thread(ContributorCapes::download, "RandomPatches contributor list");
			thread.setDaemon(true);
			thread.start();
		}
		if (skin.cape() != null || !contributors.contains(player.toString())) return skin;
		return new PlayerSkin(skin.body(), CAPE, skin.elytra() == null ? CAPE : skin.elytra(), skin.model(), skin.secure());
	}

	private static void download() {
		try {
			URLConnection connection = LIST.toURL().openConnection();
			connection.setConnectTimeout(10000);
			connection.setReadTimeout(10000);
			try (InputStream in = connection.getInputStream()) {
				contributors = new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().map(String::trim).filter(line -> !line.isEmpty()).collect(Collectors.toUnmodifiableSet());
			}
		} catch (Exception e) {
			RandomPatches.logger.warn("Could not download the contributor list: {}", e.toString());
		}
	}
}
