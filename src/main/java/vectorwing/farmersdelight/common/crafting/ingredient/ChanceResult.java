package vectorwing.farmersdelight.common.crafting.ingredient;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import vectorwing.farmersdelight.common.Configuration;

/**
 * Credits to the Create team for the implementation of results with chances!
 * <p>
 * 26.4: results are {@link ItemStackTemplate}s. JSON: {@code {"item": {"id": "..", "count": n}, "chance": f}}
 * ({@code item} also accepts a bare item id string, {@code chance} defaults to 1).
 */
public record ChanceResult(ItemStackTemplate item, float chance)
{
	public static final Codec<ChanceResult> CODEC = RecordCodecBuilder.create(inst -> inst.group(
			ItemStackTemplate.CODEC.fieldOf("item").forGetter(ChanceResult::item),
			Codec.FLOAT.optionalFieldOf("chance", 1.0f).forGetter(ChanceResult::chance)
	).apply(inst, ChanceResult::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, ChanceResult> STREAM_CODEC = StreamCodec.composite(
			ItemStackTemplate.STREAM_CODEC, ChanceResult::item,
			ByteBufCodecs.FLOAT, ChanceResult::chance,
			ChanceResult::new
	);

	/** A fresh stack of the full (un-rolled) result. */
	public ItemStack stack() {
		return item.create();
	}

	public ItemStack rollOutput(RandomSource random, int fortuneLevel) {
		int outputAmount = item.count();
		double fortuneBonus = Configuration.CUTTING_BOARD_FORTUNE_BONUS.get() * fortuneLevel;
		for (int roll = 0; roll < item.count(); roll++)
			if (random.nextFloat() > chance + fortuneBonus)
				outputAmount--;
		if (outputAmount == 0)
			return ItemStack.EMPTY;
		ItemStack out = item.create();
		out.setCount(outputAmount);
		return out;
	}

	public void write(RegistryFriendlyByteBuf buffer) {
		STREAM_CODEC.encode(buffer, this);
	}

	public static ChanceResult read(RegistryFriendlyByteBuf buffer) {
		return STREAM_CODEC.decode(buffer);
	}
}
