package vectorwing.farmersdelight.common.crafting.condition;

import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.conditions.ICondition;
import vectorwing.farmersdelight.common.Configuration;

/** Condition {@code farmersdelight:vanilla_crates_enabled}, used via {@code "neoforge:conditions"}. */
public final class VanillaCrateEnabledCondition implements ICondition
{
	public static final VanillaCrateEnabledCondition INSTANCE = new VanillaCrateEnabledCondition();
	public static final MapCodec<VanillaCrateEnabledCondition> CODEC = MapCodec.unit(INSTANCE);

	private VanillaCrateEnabledCondition() {
	}

	@Override
	public boolean test(IContext context) {
		return Configuration.ENABLE_VANILLA_CROP_CRATES.get();
	}

	@Override
	public MapCodec<? extends ICondition> codec() {
		return CODEC;
	}
}
