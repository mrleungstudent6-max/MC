package vectorwing.farmersdelight.compat.events;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Fabric-shaped callback list, driven by NeoForge's {@link PlayerInteractEvent.EntityInteract}. */
public interface UseEntityCallback
{
	Event EVENT = new Event();

	InteractionResult interact(Player player, Level level, InteractionHand hand, Entity entity, @Nullable EntityHitResult hitResult);

	final class Event
	{
		private final List<UseEntityCallback> listeners = new ArrayList<>();

		public void register(UseEntityCallback callback) {
			listeners.add(callback);
		}

		public void onEntityInteract(PlayerInteractEvent.EntityInteract e) {
			for (UseEntityCallback l : listeners) {
				InteractionResult result = l.interact(e.getEntity(), e.getLevel(), e.getHand(), e.getTarget(), null);
				if (result != InteractionResult.PASS) {
					e.setCancellationResult(result);
					e.setCanceled(true);
					return;
				}
			}
		}
	}
}
