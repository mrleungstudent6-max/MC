package vectorwing.farmersdelight.client.event;

import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import vectorwing.farmersdelight.common.Configuration;
import vectorwing.farmersdelight.common.FoodValues;
import vectorwing.farmersdelight.common.utility.TextUtils;

import java.util.List;

public class TooltipEvents
{
	public static void register() {
		NeoForge.EVENT_BUS.addListener(ItemTooltipEvent.class, e -> addTooltipToVanillaSoups(e.getItemStack(), e.getContext(), e.getFlags(), e.getToolTip()));
	}

	public static void addTooltipToVanillaSoups(ItemStack stack, Item.TooltipContext context, TooltipFlag flag, List<Component> tooltip) {
		Item food = stack.getItem();

		if (food.equals(Items.PUMPKIN_PIE)) {
			tooltip.add(Configuration.ENABLE_PUMPKIN_PIE_SNEAK_TO_PLACE.get() ? TextUtils.PLACEABLE_SNEAKING : TextUtils.PLACEABLE);
		}

		if (!Configuration.ENABLE_VANILLA_SOUP_EXTRA_EFFECTS.get() || !Configuration.ENABLE_FOOD_EFFECT_TOOLTIP.get()) {
			return;
		}

		FoodValues.FoodDef soupEffects = FoodValues.VANILLA_SOUP_EFFECTS.get(food);
		if (soupEffects != null) {
			var level = Minecraft.getInstance().level;
			float tickRate = level == null ? 20.0F : level.tickRateManager().tickrate();
			for (ConsumeEffect consumeEffect : soupEffects.consumable().onConsumeEffects()) {
				if (!(consumeEffect instanceof ApplyStatusEffectsConsumeEffect applyEffects)) continue;
				for (MobEffectInstance effectInstance : applyEffects.effects()) {
					MutableComponent effectText = Component.translatable(effectInstance.getDescriptionId());
					if (effectInstance.getDuration() > 20) {
						effectText = Component.translatable("potion.withDuration", effectText, MobEffectUtil.formatDuration(effectInstance, 1, tickRate));
					}
					tooltip.add(effectText.withStyle(effectInstance.getEffect().value().getCategory().getTooltipFormatting()));
				}
			}
		}
	}
}
