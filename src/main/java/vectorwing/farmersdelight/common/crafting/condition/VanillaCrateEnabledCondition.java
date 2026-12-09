package vectorwing.farmersdelight.common.crafting.condition;

import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.minecraft.core.HolderGetter;
import org.jspecify.annotations.Nullable;
import vectorwing.farmersdelight.common.Configuration;
import vectorwing.farmersdelight.common.registry.ModConditionCodecs;

/**
 * Fabric resource condition {@code farmersdelight:vanilla_crates_enabled}, used by the vanilla crop crate recipes and
 * their advancements via {@code "fabric:load_conditions": [{"condition": "farmersdelight:vanilla_crates_enabled"}]}.
 */
public final class VanillaCrateEnabledCondition implements ResourceCondition
{
	public static final VanillaCrateEnabledCondition INSTANCE = new VanillaCrateEnabledCondition();
	public static final MapCodec<VanillaCrateEnabledCondition> CODEC = MapCodec.unit(INSTANCE);

	private VanillaCrateEnabledCondition() {
	}

	@Override
	public ResourceConditionType<?> getType() {
		return ModConditionCodecs.VANILLA_CRATE_ENABLED;
	}

	@Override
	public boolean test(HolderGetter.@Nullable Provider registryLookup) {
		return Configuration.ENABLE_VANILLA_CROP_CRATES.get();
	}
}
