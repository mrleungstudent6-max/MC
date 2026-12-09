package vectorwing.farmersdelight.compat.events;

import net.minecraft.server.MinecraftServer;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Fabric-shaped lifecycle callbacks, driven by NeoForge's ServerStarting/ServerStartedEvent. */
public final class ServerLifecycleEvents
{
	public static final Hook SERVER_STARTING = new Hook();
	public static final Hook SERVER_STARTED = new Hook();

	private ServerLifecycleEvents() {
	}

	public static final class Hook
	{
		private final List<Consumer<MinecraftServer>> listeners = new ArrayList<>();

		public void register(Consumer<MinecraftServer> listener) {
			listeners.add(listener);
		}

		public void fire(MinecraftServer server) {
			listeners.forEach(l -> l.accept(server));
		}
	}
}
