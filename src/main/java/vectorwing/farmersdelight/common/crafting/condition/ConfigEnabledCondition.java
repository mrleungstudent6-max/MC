package vectorwing.farmersdelight.common.crafting.condition;

import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.minecraft.core.HolderGetter;
import org.jspecify.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Generic "config switch is on" resource condition (no JSON fields). Used for data that upstream gated in code,
 * e.g. the villager/wandering trader trades that are data-driven in 26.4.
 */
public final class ConfigEnabledCondition implements ResourceCondition
{
	private final Supplier<ResourceConditionType<?>> type;
	private final Supplier<Boolean> config;

	public ConfigEnabledCondition(Supplier<ResourceConditionType<?>> type, Supplier<Boolean> config) {
		this.type = type;
		this.config = config;
	}

	@Override
	public ResourceConditionType<?> getType() {
		return type.get();
	}

	@Override
	public boolean test(HolderGetter.@Nullable Provider registryLookup) {
		return config.get();
	}
}
