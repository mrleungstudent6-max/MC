package vectorwing.farmersdelight;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import vectorwing.farmersdelight.common.BlockEntitiesInit;
import vectorwing.farmersdelight.common.ConfigLoader;
import vectorwing.farmersdelight.common.CraftingInit;
import vectorwing.farmersdelight.common.EventsInit;
import vectorwing.farmersdelight.common.registry.*;
import vectorwing.farmersdelight.common.world.VillageStructures;

public class FarmersDelight implements ModInitializer
{
	public static final String MODID = "farmersdelight";
	public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

	@Override
	public void onInitialize() {
		ConfigLoader.load();

		// Registration order matters: sounds before blocks (rope fence gate), blocks before items and block entities.
		ModSounds.SOUNDS.register();
		ModBlocks.BLOCKS.register();
		ModEffects.EFFECTS.register();
		ModParticleTypes.PARTICLE_TYPES.register();
		ModItems.ITEMS.register();
		ModDataComponents.DATA_COMPONENTS.register();
		ModDataComponents.ENCHANTMENT_EFFECT_COMPONENTS.register();
		ModEntityTypes.ENTITIES.register();
		ModCreativeTabs.CREATIVE_TABS.register();

		BlockEntitiesInit.init();
		CraftingInit.init();
		ModBiomeFeatures.init();
		ModPlacementModifiers.init();
		ModBiomeModifiers.init();
		VillageStructures.register();
		EventsInit.init();
		vectorwing.farmersdelight.common.selftest.SelfTest.init();
	}
}
