package net.tejty.gamediscs.component;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.tejty.gamediscs.util.Registrar;

public class DataComponentRegistry {
    public static final Registrar<DataComponentType<?>> COMPONENTS = new Registrar<>(Registries.DATA_COMPONENT_TYPE);

    public static final Registrar.Entry<DataComponentType<BestScoreComponent>> BEST_SCORE = COMPONENTS.add("best_score",
            id -> DataComponentType.<BestScoreComponent>builder()
                    .persistent(BestScoreComponent.CODEC)
                    .networkSynchronized(BestScoreComponent.STREAM_CODEC)
                    .build());
}
