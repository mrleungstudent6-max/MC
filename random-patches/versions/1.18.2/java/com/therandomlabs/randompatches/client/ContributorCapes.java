package com.therandomlabs.randompatches.client;

import com.therandomlabs.randompatches.RandomPatches;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.resources.Identifier;

public final class ContributorCapes {
	public static final Identifier CAPE = Identifier.tryParse("randompatches:textures/contributor_cape.png");
	private static final String LIST = "https://raw.githubusercontent.com/TheRandomLabs/RandomPatches/misc/contributors.txt";
	private static volatile Set<String> contributors = Collections.emptySet();
	private static boolean started;

	private ContributorCapes() {}

	/** Render thread only. The list is downloaded in the background when it is needed for the first time. */
	public static boolean has(UUID player) {
		if (!RandomPatches.config().client.contributorCapes) return false;
		if (!started) {
			started = true;
			Thread thread = new Thread(ContributorCapes::download, "RandomPatches contributor list");
			thread.setDaemon(true);
			thread.start();
		}
		return contributors.contains(player.toString());
	}

	private static void download() {
		try {
			java.net.URLConnection connection = new URL(LIST).openConnection();
			connection.setConnectTimeout(10000);
			connection.setReadTimeout(10000);
			Set<String> ids = new HashSet<>();
			try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
				for (String line; (line = reader.readLine()) != null;) ids.add(line.trim());
			}
			contributors = ids;
		} catch (IOException e) {
			RandomPatches.logger.warn("Could not download the contributor list: {}", e.toString());
		}
	}
}
