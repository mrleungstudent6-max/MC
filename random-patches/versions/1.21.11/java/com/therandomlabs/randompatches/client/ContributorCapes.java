package com.therandomlabs.randompatches.client;

import com.therandomlabs.randompatches.RandomPatches;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;

/** Gives capes to the contributors of the original mod. */
public final class ContributorCapes {
	private static final URI LIST = URI.create("https://raw.githubusercontent.com/TheRandomLabs/RandomPatches/misc/contributors.txt");
	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(RandomPatches.MOD_ID, "textures/contributor_cape.png");
	private static final ClientAsset.Texture CAPE = new ClientAsset.ResourceTexture(TEXTURE, TEXTURE);
	private static volatile Set<String> contributors = Collections.emptySet();
	private static boolean started;

	private ContributorCapes() {}

	public static synchronized void download() {
		if (started) return;
		started = true;
		Thread thread = new Thread(() -> {
			try {
				URLConnection connection = LIST.toURL().openConnection();
				connection.setConnectTimeout(10000);
				connection.setReadTimeout(10000);
				try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
					contributors = reader.lines().map(String::trim).collect(Collectors.toSet());
				}
			} catch (Exception e) {
				RandomPatches.logger.warn("Could not download the list of contributors: {}", e.toString());
			}
		}, "RandomPatches contributors");
		thread.setDaemon(true);
		thread.start();
	}

	public static PlayerSkin withCape(UUID player, PlayerSkin skin) {
		if (skin == null || skin.cape() != null || contributors.isEmpty() || !RandomPatches.config().client.contributorCapes || !contributors.contains(player.toString())) return skin;
		return new PlayerSkin(skin.body(), CAPE, skin.elytra() == null ? CAPE : skin.elytra(), skin.model(), skin.secure());
	}
}
