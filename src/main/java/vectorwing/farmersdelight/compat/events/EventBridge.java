package vectorwing.farmersdelight.compat.events;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

/** Wires the Fabric-shaped callback lists to the NeoForge game bus. */
public final class EventBridge
{
	private EventBridge() {
	}

	public static void init() {
		IEventBus bus = NeoForge.EVENT_BUS;
		bus.addListener(PlayerInteractEvent.RightClickBlock.class, UseBlockCallback.EVENT::onRightClickBlock);
		bus.addListener(PlayerInteractEvent.EntityInteract.class, UseEntityCallback.EVENT::onEntityInteract);
		bus.addListener(ServerStartingEvent.class, e -> ServerLifecycleEvents.SERVER_STARTING.fire(e.getServer()));
		bus.addListener(ServerStartedEvent.class, e -> ServerLifecycleEvents.SERVER_STARTED.fire(e.getServer()));
	}
}
