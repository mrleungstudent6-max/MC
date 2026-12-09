package vectorwing.farmersdelight.client.event;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import vectorwing.farmersdelight.common.item.SkilletItem;
import vectorwing.farmersdelight.common.registry.ModDataComponents;

public class KeybindEvents
{
	public static void register() {
		// Run on start tick so inputs don't get eaten up.
		ClientTickEvents.START_CLIENT_TICK.register(KeybindEvents::preClientTick);
	}

	private static void preClientTick(Minecraft mc) {
		Player player = mc.player;
		if (player != null && player.isUsingItem()) {
			ItemStack useItem = player.getUseItem();
			if (useItem.getItem() instanceof SkilletItem && !useItem.has(ModDataComponents.SKILLET_FLIP_TIMESTAMP.get())) {
				while (mc.options.keyAttack.consumeClick()) {
					// TODO(port): send the flip packet with ClientPlayNetworking.send(FlipSkilletPayload.INSTANCE) once the
					// networking workstream provides the payload (upstream: common/network/payload/FlipSkilletPayload).
				}
			}
		}
	}
}
