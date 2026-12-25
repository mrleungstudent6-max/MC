package net.tejty.gamediscs.item.custom;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class GameDiscItem extends Item {
    private final Component name;

    public GameDiscItem(Properties properties, Component name) {
        super(properties.stacksTo(1));
        this.name = name;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        // Name of the game, all discs are called "Game Disc"
        tooltip.accept(name);
    }
}
