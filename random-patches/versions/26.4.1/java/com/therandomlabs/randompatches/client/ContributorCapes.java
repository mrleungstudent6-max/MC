package com.therandomlabs.randompatches.client;

import com.therandomlabs.randompatches.RandomPatches;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;

/** Capes for the people who worked on the original mod. */
public final class ContributorCapes {
	private static final URI LIST = URI.create("https://raw.githubusercontent.com/TheRandomLabs/RandomPatches/misc/contributors.txt");
	private static final ClientAsset.ResourceTexture CAPE = new ClientAsset.ResourceTexture(
			Identifier.parse("randompatches:contributor_cape"), Identifier.parse("randompatches:textures/contributor_cape.png"));
	private static volatile Set<String> contributors = Set.of();

	private ContributorCapes() {}

	public static void download() {
		if (!RandomPatches.config().client.contributorCapes) return;
		Thread thread = new Thread(() -> {
			try (HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build()) {
				HttpResponse<String> response = client.send(HttpRequest.newBuilder(LIST).timeout(Duration.ofSeconds(20)).build(), HttpResponse.BodyHandlers.ofString());
				if (response.statusCode() == 200) contributors = response.body().lines().map(String::trim).filter(line -> !line.isEmpty()).collect(Collectors.toSet());
			} catch (Exception e) {
				RandomPatches.logger.info("Could not download the list of contributors: {}", e.toString());
			}
		}, "RandomPatches contributors");
		thread.setDaemon(true);
		thread.start();
	}

	public static boolean has(UUID player) {
		return !contributors.isEmpty() && RandomPatches.config().client.contributorCapes && contributors.contains(player.toString());
	}

	public static PlayerSkin add(PlayerSkin skin) {
		return new PlayerSkin(skin.body(), CAPE, skin.elytra() == null ? CAPE : skin.elytra(), skin.model(), skin.secure());
	}
}
