package vectorwing.farmersdelight.compat.events;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.ArrayList;
import java.util.List;

/** Fabric-shaped callback list, driven by NeoForge's {@link PlayerInteractEvent.RightClickBlock}. */
public interface UseBlockCallback
{
	Event EVENT = new Event();

	InteractionResult interact(Player player, Level level, InteractionHand hand, BlockHitResult hitResult);

	final class Event
	{
		private final List<UseBlockCallback> listeners = new ArrayList<>();

		public void register(UseBlockCallback callback) {
			listeners.add(callback);
		}

		public void onRightClickBlock(PlayerInteractEvent.RightClickBlock e) {
			for (UseBlockCallback l : listeners) {
				InteractionResult result = l.interact(e.getEntity(), e.getLevel(), e.getHand(), e.getHitVec());
				if (result != InteractionResult.PASS) {
					e.setCancellationResult(result);
					e.setCanceled(true);
					return;
				}
			}
		}
	}
}
