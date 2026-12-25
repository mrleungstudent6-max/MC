package net.tejty.gamediscs.forge.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;

public class ItemTagModifier extends LootModifier {
    public static final MapCodec<ItemTagModifier> CODEC = RecordCodecBuilder.mapCodec(inst -> codecStart(inst)
            .and(TagKey.codec(Registries.ITEM).fieldOf("tag").forGetter(m -> m.tag))
            .apply(inst, ItemTagModifier::new));

    private final TagKey<Item> tag;

    public ItemTagModifier(LootItemCondition[] conditions, TagKey<Item> tag) {
        super(conditions);
        this.tag = tag;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(LootTable table, ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        // One random item of the tag
        BuiltInRegistries.ITEM.getRandomElementOf(tag, context.getRandom()).ifPresent(item -> generatedLoot.add(new ItemStack(item)));
        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
