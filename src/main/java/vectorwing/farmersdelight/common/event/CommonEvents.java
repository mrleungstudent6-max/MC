package vectorwing.farmersdelight.common.event;

import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.Configuration;
import vectorwing.farmersdelight.common.FoodValues;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Ports of upstream {@code CommonEvents} (LivingEntityUseItemEvent.Finish: vanilla soup extra effects) and
 * {@code CommonModBusEvents} (ModifyDefaultComponentsEvent: stackable soups, rabbit stew buff).
 * In 26.4 consume effects are data components, so all three become {@link DefaultItemComponentEvents#MODIFY}.
 * Config values are read when the callback fires (after {@link vectorwing.farmersdelight.common.ConfigLoader#load()}).
 */
public class CommonEvents
{
	private static boolean registered = false;

	public static synchronized void register() {
		if (registered) return;
		registered = true;
		DefaultItemComponentEvents.MODIFY.register(CommonEvents::onModifyDefaultComponents);
	}

	private static void onModifyDefaultComponents(DefaultItemComponentEvents.ModifyContext context) {
		if (Configuration.ENABLE_STACKABLE_SOUP_ITEMS.get()) {
			Set<Identifier> soupIds = new HashSet<>();
			for (String key : Configuration.SOUP_ITEM_LIST.get()) {
				Identifier id = Identifier.tryParse(key);
				if (id != null) {
					soupIds.add(id);
				} else {
					FarmersDelight.LOGGER.warn("Invalid item id '{}' in config soupItemList", key);
				}
			}
			context.modify(item -> soupIds.contains(BuiltInRegistries.ITEM.getKey(item)),
					(builder, item) -> builder.set(DataComponents.MAX_STACK_SIZE, 16));
		}

		if (Configuration.ENABLE_RABBIT_STEW_BUFF.get()) {
			context.modify(Items.RABBIT_STEW, builder -> {
				builder.set(DataComponents.FOOD, FoodValues.RABBIT_STEW_BUFF.food());
				builder.set(DataComponents.CONSUMABLE, FoodValues.RABBIT_STEW_BUFF.consumable());
			});
		}

		if (Configuration.ENABLE_VANILLA_SOUP_EXTRA_EFFECTS.get()) {
			for (Map.Entry<Item, FoodValues.FoodDef> entry : FoodValues.VANILLA_SOUP_EFFECTS.entrySet()) {
				Item soup = entry.getKey();
				// Upstream skipped rabbit stew when the buff is on (the buffed food already grants Nourishment).
				if (soup == Items.RABBIT_STEW && Configuration.ENABLE_RABBIT_STEW_BUFF.get()) {
					continue;
				}
				// Vanilla soups use Consumables.DEFAULT_FOOD (Items: .food(Foods.X) -> DEFAULT_FOOD); append FD's effects.
				Consumable base = Consumables.DEFAULT_FOOD;
				List<ConsumeEffect> effects = new ArrayList<>(base.onConsumeEffects());
				effects.addAll(entry.getValue().consumable().onConsumeEffects());
				Consumable withEffects = new Consumable(base.consumeSeconds(), base.animation(), base.sound(), base.hasConsumeParticles(), List.copyOf(effects));
				context.modify(soup, builder -> builder.set(DataComponents.CONSUMABLE, withEffects));
			}
		}
	}
}
