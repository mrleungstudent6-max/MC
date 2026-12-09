package vectorwing.farmersdelight.common.registry;

import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import vectorwing.farmersdelight.common.Configuration;
import vectorwing.farmersdelight.common.crafting.condition.ConfigEnabledCondition;
import vectorwing.farmersdelight.common.crafting.condition.VanillaCrateEnabledCondition;
import vectorwing.farmersdelight.common.utility.RecipeUtils;

/** NeoForge condition codecs, usable as {@code "neoforge:conditions": [{"type": "farmersdelight:..."}]}. */
public class ModConditionCodecs
{
	public static final MapCodec<ConfigEnabledCondition> FARMER_TRADES_ENABLED = configCodec(Configuration.ENABLE_FARMERS_BUY_FD_CROPS);
	public static final MapCodec<ConfigEnabledCondition> WANDERING_TRADER_TRADES_ENABLED = configCodec(Configuration.ENABLE_WANDERING_TRADER_SELLS_FD_ITEMS);

	private static MapCodec<ConfigEnabledCondition> configCodec(Configuration.Value<Boolean> value) {
		MapCodec<ConfigEnabledCondition>[] holder = new MapCodec[1];
		ConfigEnabledCondition instance = new ConfigEnabledCondition(() -> holder[0], value);
		holder[0] = MapCodec.unit(instance);
		return holder[0];
	}

	public static void register(RegisterEvent event) {
		event.register(NeoForgeRegistries.Keys.CONDITION_CODECS, helper -> {
			helper.register(RecipeUtils.FDLocation("vanilla_crates_enabled"), VanillaCrateEnabledCondition.CODEC);
			helper.register(RecipeUtils.FDLocation("farmer_trades_enabled"), FARMER_TRADES_ENABLED);
			helper.register(RecipeUtils.FDLocation("wandering_trader_trades_enabled"), WANDERING_TRADER_TRADES_ENABLED);
		});
	}
}
