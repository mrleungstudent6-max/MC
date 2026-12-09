package vectorwing.farmersdelight.common.registry;

import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import vectorwing.farmersdelight.common.Configuration;
import vectorwing.farmersdelight.common.crafting.condition.ConfigEnabledCondition;
import vectorwing.farmersdelight.common.crafting.condition.VanillaCrateEnabledCondition;
import vectorwing.farmersdelight.common.utility.RecipeUtils;

/**
 * Fabric resource condition types (replace NeoForge ICondition codecs). Usage in JSON:
 * {@code "fabric:load_conditions": [{"condition": "farmersdelight:vanilla_crates_enabled"}]}.
 */
public class ModConditionCodecs
{
	public static final ResourceConditionType<VanillaCrateEnabledCondition> VANILLA_CRATE_ENABLED =
			ResourceConditionType.create(RecipeUtils.FDLocation("vanilla_crates_enabled"), VanillaCrateEnabledCondition.CODEC);

	/** Gate for the data-driven farmer trades (upstream VillagerEvents, config enableFarmerFDTrades). */
	public static final ResourceConditionType<ConfigEnabledCondition> FARMER_TRADES_ENABLED = configCondition("farmer_trades_enabled", Configuration.ENABLE_FARMERS_BUY_FD_CROPS);

	/** Gate for the data-driven wandering trader trades (upstream VillagerEvents, config enableWanderingTraderFDTrades). */
	public static final ResourceConditionType<ConfigEnabledCondition> WANDERING_TRADER_TRADES_ENABLED = configCondition("wandering_trader_trades_enabled", Configuration.ENABLE_WANDERING_TRADER_SELLS_FD_ITEMS);

	@SuppressWarnings("unchecked")
	private static ResourceConditionType<ConfigEnabledCondition> configCondition(String name, Configuration.Value<Boolean> value) {
		ResourceConditionType<ConfigEnabledCondition>[] holder = new ResourceConditionType[1];
		ConfigEnabledCondition instance = new ConfigEnabledCondition(() -> holder[0], value);
		holder[0] = ResourceConditionType.create(RecipeUtils.FDLocation(name), MapCodec.unit(instance));
		return holder[0];
	}

	private static boolean registered = false;

	public static synchronized void register() {
		if (registered) return;
		registered = true;
		ResourceConditions.register(VANILLA_CRATE_ENABLED);
		ResourceConditions.register(FARMER_TRADES_ENABLED);
		ResourceConditions.register(WANDERING_TRADER_TRADES_ENABLED);
	}
}
