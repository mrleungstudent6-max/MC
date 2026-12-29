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
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.Identifier;

public final class ContributorCapes {
	private static final Identifier CAPE = Identifier.tryParse("randompatches:textures/contributor_cape.png");
	private static volatile Set<String> contributors = Collections.emptySet();

	private ContributorCapes() {}

	static void download() {
		Thread thread = new Thread(() -> {
			try {
				URLConnection connection = URI.create("https://raw.githubusercontent.com/TheRandomLabs/RandomPatches/misc/contributors.txt").toURL().openConnection();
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

	public static boolean has(UUID player) {
		return !contributors.isEmpty() && RandomPatches.config().client.contributorCapes && contributors.contains(player.toString());
	}

	public static PlayerSkin add(PlayerSkin skin) {
		return new PlayerSkin(skin.texture(), skin.textureUrl(), CAPE, skin.elytraTexture() == null ? CAPE : skin.elytraTexture(), skin.model(), skin.secure());
	}
}
