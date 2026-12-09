package vectorwing.farmersdelight.client.event;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import vectorwing.farmersdelight.common.network.payload.FlipSkilletPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import vectorwing.farmersdelight.common.item.SkilletItem;
import vectorwing.farmersdelight.common.registry.ModDataComponents;

public class KeybindEvents
{
	public static void register() {
		// Run on start tick so inputs don't get eaten up.
		NeoForge.EVENT_BUS.addListener(ClientTickEvent.Pre.class, e -> preClientTick(Minecraft.getInstance()));
	}

	private static void preClientTick(Minecraft mc) {
		Player player = mc.player;
		if (player != null && player.isUsingItem()) {
			ItemStack useItem = player.getUseItem();
			if (useItem.getItem() instanceof SkilletItem && !useItem.has(ModDataComponents.SKILLET_FLIP_TIMESTAMP.get())) {
				while (mc.options.keyAttack.consumeClick()) {
					ClientPacketDistributor.sendToServer(FlipSkilletPayload.INSTANCE);
				}
			}
		}
	}
}
