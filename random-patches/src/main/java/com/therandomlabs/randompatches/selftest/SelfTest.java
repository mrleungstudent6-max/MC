//#if selftest
package com.therandomlabs.randompatches.selftest;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.MixinEnvironment;

/** Only in builds with -Pselftest: applies every mixin right away, so that a broken one is found without playing. */
public final class SelfTest {
	private SelfTest() {}

	public static void run() {
		try {
			MixinEnvironment.getCurrentEnvironment().audit();
			RandomPatches.logger.info("SELFTEST mixin audit PASSED");
			// The run folders of servers are called <version>-server
			if (!java.nio.file.Paths.get("").toAbsolutePath().toString().endsWith("-server")) SelfTestClient.start();
		} catch (Throwable e) {
			RandomPatches.logger.error("SELFTEST mixin audit FAILED", e);
			Runtime.getRuntime().halt(1);
		}
	}
}
//#endif
