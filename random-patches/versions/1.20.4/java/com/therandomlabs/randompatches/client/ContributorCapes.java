package com.therandomlabs.randompatches.client;

import com.therandomlabs.randompatches.RandomPatches;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import net.minecraft.resources.Identifier;

/** The list is downloaded once, the first time a player is drawn. */
public final class ContributorCapes {
	private static final String LIST = "https://raw.githubusercontent.com/TheRandomLabs/RandomPatches/misc/contributors.txt";
	private static final Identifier CAPE = new Identifier(RandomPatches.MOD_ID, "textures/contributor_cape.png");
	private static volatile Set<String> contributors = Collections.emptySet();
	private static boolean started;

	private ContributorCapes() {}

	/** Null if the player is not a contributor. */
	public static Identifier get(UUID player) {
		if (!RandomPatches.config().client.contributorCapes) return null;
		if (!started) {
			started = true;
			Thread thread = new Thread(ContributorCapes::download, "RandomPatches contributors");
			thread.setDaemon(true);
			thread.start();
		}
		return !contributors.isEmpty() && contributors.contains(player.toString()) ? CAPE : null;
	}

	private static void download() {
		try {
			HttpURLConnection connection = (HttpURLConnection) new URL(LIST).openConnection();
			connection.setConnectTimeout(10000);
			connection.setReadTimeout(10000);
			try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
				contributors = reader.lines().map(String::trim).filter(line -> !line.isEmpty()).collect(Collectors.toSet());
			}
		} catch (Exception e) {
			RandomPatches.logger.warn("Could not download the list of contributors: {}", e.toString());
		}
	}
}
