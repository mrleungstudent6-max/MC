package com.therandomlabs.randompatches.client;

import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.config.RPConfig;
import com.therandomlabs.randompatches.loader.LoaderHooks;
import com.therandomlabs.randompatches.util.Compat;
import java.text.NumberFormat;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;

/** Fills in the variables of the custom window titles. */
public final class WindowTitle {
	private static final Pattern VARIABLE = Pattern.compile("\\$(\\$\\{[^}]*}|\\{([^}]*)})");

	private WindowTitle() {}

	/** @param activity "Singleplayer" etc., or null outside of a world */
	public static String get(String activity) {
		RPConfig.Window config = RandomPatches.config().window;
		return replace(activity == null ? config.title : config.titleWithActivity, activity);
	}

	static String replace(String title, String activity) {
		Matcher matcher = VARIABLE.matcher(title);
		StringBuffer result = new StringBuffer();
		while (matcher.find()) {
			String value = matcher.group(2) == null ? matcher.group(1) : lookup(matcher.group(2), activity); // $${x} is an escaped ${x}
			matcher.appendReplacement(result, Matcher.quoteReplacement(value == null ? matcher.group() : value));
		}
		return matcher.appendTail(result).toString();
	}

	private static String lookup(String key, String activity) {
		if (key.startsWith("modversion:")) return LoaderHooks.modVersion(key.substring("modversion:".length()));
		switch (key) {
			case "mcversion":
				return Compat.minecraftVersion();
			case "activity":
				return activity;
			case "username":
				return Minecraft.getInstance().getUser().getName();
			case "modsloaded":
				return NumberFormat.getInstance().format(LoaderHooks.modCount());
			default:
				return null;
		}
	}
}
