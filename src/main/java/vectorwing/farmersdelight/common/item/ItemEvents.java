package vectorwing.farmersdelight.common.item;

import vectorwing.farmersdelight.compat.events.UseBlockCallback;
import vectorwing.farmersdelight.compat.events.UseEntityCallback;
import net.minecraft.world.InteractionResult;

/**
 * Fabric replacement for the NeoForge {@code @EventBusSubscriber} classes nested in items.
 * Registered once (idempotent); called from ModItems' static initializer, and may also be called explicitly from mod init.
 */
public class ItemEvents
{
	private static boolean registered = false;

	public static synchronized void register() {
		if (registered) {
			return;
		}
		registered = true;

		UseBlockCallback.EVENT.register(KnifeItem::onCakeInteraction);
		UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			InteractionResult result = DogFoodItem.onDogFoodApplied(player, level, hand, entity, hitResult);
			if (result != InteractionResult.PASS) {
				return result;
			}
			return HorseFeedItem.onHorseFeedApplied(player, level, hand, entity, hitResult);
		});
	}
}
