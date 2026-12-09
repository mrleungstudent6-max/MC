package vectorwing.farmersdelight;

import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import vectorwing.farmersdelight.common.ConfigLoader;
import vectorwing.farmersdelight.common.block.entity.BlockEntityCapabilities;
import vectorwing.farmersdelight.common.registry.*;
import vectorwing.farmersdelight.compat.DeferredRegister;

@Mod(FarmersDelight.MODID)
public class FarmersDelight
{
	public static final String MODID = "farmersdelight";
	public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

	public FarmersDelight(IEventBus modBus, ModContainer container) {
		ConfigLoader.load();

		// Load the registry classes so their DeferredRegisters exist (entries are only built inside RegisterEvent).
		// ModEffects is intentionally NOT touched here: it registers eagerly and must be loaded inside the event.
		ModSounds.SOUNDS.hashCode();
		ModBlocks.BLOCKS.hashCode();
		ModParticleTypes.PARTICLE_TYPES.hashCode();
		ModItems.ITEMS.hashCode();
		ModDataComponents.DATA_COMPONENTS.hashCode();
		ModDataComponents.ENCHANTMENT_EFFECT_COMPONENTS.hashCode();
		ModEntityTypes.ENTITIES.hashCode();
		ModCreativeTabs.CREATIVE_TABS.hashCode();
		ModBlockEntityTypes.TILES.hashCode();
		ModMenuTypes.MENU_TYPES.hashCode();
		ModRecipeTypes.RECIPE_TYPES.hashCode();
		ModRecipeTypes.RECIPE_BOOK_CATEGORIES.hashCode();
		ModRecipeSerializers.RECIPE_SERIALIZERS.hashCode();
		ModLootFunctions.LOOT_FUNCTIONS.hashCode();

		modBus.addListener(FarmersDelight::onRegister);
		modBus.addListener(BlockEntityCapabilities::registerCapabilities);
		modBus.addListener(FarmersDelight::onCommonSetup);
		modBus.addListener(ModLootModifiers::registerDataPackRegistry);
		modBus.addListener(vectorwing.farmersdelight.common.event.CommonEvents::onModifyDefaultComponents);
		vectorwing.farmersdelight.compat.events.EventBridge.init();
		vectorwing.farmersdelight.common.world.VillageStructures.register();
		vectorwing.farmersdelight.common.network.ModNetworking.register(modBus);

		if (net.neoforged.fml.loading.FMLEnvironment.getDist().isClient()) {
			vectorwing.farmersdelight.client.FarmersDelightClient.init(modBus);
		}
		vectorwing.farmersdelight.common.selftest.SelfTest.init();
	}

	private static void onRegister(RegisterEvent event) {
		var key = event.getRegistryKey();
		if (key.equals(Registries.MOB_EFFECT)) {
			ModEffects.NOURISHMENT.hashCode(); // class init registers both effects inside the open registry
		}
		if (key.equals(Registries.TRIGGER_TYPE)) {
			ModAdvancements.init();
		}
		if (key.equals(Registries.FEATURE_TYPE)) {
			ModBiomeFeatures.init();
		}
		if (key.equals(Registries.PLACEMENT_MODIFIER_TYPE)) {
			ModPlacementModifiers.init();
		}
		DeferredRegister.registerFor(key);
		ModConditionCodecs.register(event);
		ModBiomeModifiers.register(event);
		ModLootModifiers.registerSerializers(event);
	}

	private static void onCommonSetup(FMLCommonSetupEvent event) {
		event.enqueueWork(() -> {
			vectorwing.farmersdelight.common.block.entity.dispenser.CuttingBoardDispenseBehavior.register();
		});
	}
}
