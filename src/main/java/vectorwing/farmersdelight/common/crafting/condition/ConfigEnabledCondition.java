package vectorwing.farmersdelight.common.crafting.condition;

import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.conditions.ICondition;

import java.util.function.Supplier;

/** Generic "config switch is on" condition (no JSON fields), e.g. for the data-driven villager trades. */
public final class ConfigEnabledCondition implements ICondition
{
	private final Supplier<MapCodec<? extends ICondition>> codec;
	private final Supplier<Boolean> config;

	public ConfigEnabledCondition(Supplier<MapCodec<? extends ICondition>> codec, Supplier<Boolean> config) {
		this.codec = codec;
		this.config = config;
	}

	@Override
	public boolean test(IContext context) {
		return config.get();
	}

	@Override
	public MapCodec<? extends ICondition> codec() {
		return codec.get();
	}
}
