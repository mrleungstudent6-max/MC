package com.therandomlabs.randompatches;

import com.therandomlabs.randompatches.config.RPConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Must not refer to Minecraft classes: it is used by the mixin plugin before the game is loaded. */
public final class RandomPatches {
	public static final String MOD_ID = "randompatches";
	public static final Logger logger = LogManager.getLogger(MOD_ID);
	private static RPConfig config;

	private RandomPatches() {}

	/** Called by every loader on both sides. */
	public static void init() {
		config();
		//#if selftest
		com.therandomlabs.randompatches.selftest.SelfTest.run();
		//#endif
	}

	public static RPConfig config() {
		if (config == null) reloadConfig();
		return config;
	}

	public static void reloadConfig() {
		config = RPConfig.load();
	}
}
