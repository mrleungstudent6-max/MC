package vectorwing.farmersdelight.common.item;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;

public class HotCocoaItem extends DrinkableItem
{
	public HotCocoaItem(Item.Properties properties) {
		super(properties, false, true);
	}

	@Override
	public void affectConsumer(ItemStack stack, Level level, LivingEntity consumer) {
		// 26.4 has no "cures"; every harmful effect is a candidate.
		ArrayList<Holder<MobEffect>> compatibleEffects = new ArrayList<>();
		for (MobEffectInstance effect : consumer.getActiveEffects()) {
			if (effect.getEffect().value().getCategory().equals(MobEffectCategory.HARMFUL)) {
				compatibleEffects.add(effect.getEffect());
			}
		}

		if (!compatibleEffects.isEmpty()) {
			consumer.removeEffect(compatibleEffects.get(level.getRandom().nextInt(compatibleEffects.size())));
		}
	}
}
