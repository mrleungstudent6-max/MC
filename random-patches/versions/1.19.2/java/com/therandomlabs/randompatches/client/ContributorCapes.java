package com.therandomlabs.randompatches.client;

import com.therandomlabs.randompatches.RandomPatches;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import net.minecraft.resources.Identifier;

/** Capes for the people listed by the original mod. */
public final class ContributorCapes {
	public static final Identifier CAPE = Identifier.tryParse("randompatches:textures/contributor_cape.png");
	private static final String LIST = "https://raw.githubusercontent.com/TheRandomLabs/RandomPatches/misc/contributors.txt";
	private static volatile Set<String> contributors = Collections.emptySet();
	private static boolean requested;

	private ContributorCapes() {}

	/** The list is downloaded in the background when the first player is drawn. */
	public static boolean has(UUID player) {
		if (!requested) {
			requested = true;
			Thread thread = new Thread(ContributorCapes::download, "RandomPatches contributor list");
			thread.setDaemon(true);
			thread.start();
		}
		return contributors.contains(player.toString());
	}

	private static void download() {
		try {
			URLConnection connection = new URL(LIST).openConnection();
			connection.setConnectTimeout(10000);
			connection.setReadTimeout(10000);
			try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
				contributors = reader.lines().map(String::trim).collect(Collectors.toSet());
			}
		} catch (Exception e) {
			RandomPatches.logger.warn("Could not download the list of contributors: {}", e.toString());
		}
	}
}
