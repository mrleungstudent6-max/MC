//#if selftest
package com.therandomlabs.randompatches.selftest;

import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.client.ConfigScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;

/** Waits for the title screen, shows the config screen for a while and closes it, which saves the config. */
final class SelfTestClient {
	private SelfTestClient() {}

	private static Screen screen() {
		//#if mc >= 260200
		return Minecraft.getInstance().gui == null ? null : Minecraft.getInstance().gui.screen();
		//#else
		return Minecraft.getInstance().screen;
		//#endif
	}

	private static void setScreen(Screen screen) {
		//#if mc >= 260200
		Minecraft.getInstance().gui.setScreen(screen);
		//#else
		Minecraft.getInstance().setScreen(screen);
		//#endif
	}

	private static boolean loading() {
		//#if mc >= 260200
		return Minecraft.getInstance().gui.overlay() != null;
		//#else
		return Minecraft.getInstance().getOverlay() != null;
		//#endif
	}

	static void start() {
		Thread thread = new Thread(() -> {
			try {
				while (Minecraft.getInstance() == null || !(screen() instanceof TitleScreen) || loading()) Thread.sleep(200);
				RandomPatches.logger.info("SELFTEST title screen");
				run(() -> setScreen(new ConfigScreen(screen())));
				Thread.sleep(3000);
				if (!(screen() instanceof ConfigScreen)) throw new IllegalStateException("config screen is not open: " + screen());
				RandomPatches.logger.info("SELFTEST config screen open");
				Thread.sleep(8000);
				run(() -> screen().onClose());
				if (!(screen() instanceof TitleScreen)) throw new IllegalStateException("not back on the title screen: " + screen());
				RandomPatches.logger.info("SELFTEST config screen closed");
			} catch (Throwable e) {
				RandomPatches.logger.error("SELFTEST client FAILED", e);
			}
		}, "RandomPatches self test");
		thread.setDaemon(true);
		thread.start();
	}

	private static void run(Runnable task) throws Exception {
		java.util.concurrent.CompletableFuture<Void> done = new java.util.concurrent.CompletableFuture<>();
		Minecraft.getInstance().execute(() -> {
			try {
				task.run();
				done.complete(null);
			} catch (Throwable e) {
				done.completeExceptionally(e);
			}
		});
		done.get(60, java.util.concurrent.TimeUnit.SECONDS);
	}
}
//#endif
