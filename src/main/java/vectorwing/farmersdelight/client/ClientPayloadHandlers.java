package vectorwing.farmersdelight.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.BoneMealItem;
import vectorwing.farmersdelight.common.network.payload.RichSoilBoostParticlesPayload;

public final class ClientPayloadHandlers
{
	private ClientPayloadHandlers() {
	}

	public static void richSoilBoost(RichSoilBoostParticlesPayload payload) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level != null) BoneMealItem.addGrowthParticles(mc.level, payload.pos(), 15);
	}
}
