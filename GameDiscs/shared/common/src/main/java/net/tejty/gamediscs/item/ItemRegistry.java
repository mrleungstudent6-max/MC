package net.tejty.gamediscs.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.tejty.gamediscs.item.custom.GameDiscItem;
import net.tejty.gamediscs.item.custom.GamingConsoleItem;
import net.tejty.gamediscs.util.Registrar;

import java.util.function.Function;

public class ItemRegistry {
    public static final Registrar<Item> ITEMS = new Registrar<>(Registries.ITEM);

    // Gaming Console
    public static final Registrar.Entry<Item> GAMING_CONSOLE = item("gaming_console", prop -> new GamingConsoleItem(prop.rarity(Rarity.UNCOMMON)));

    // Game Discs
    public static final Registrar.Entry<Item> GAME_DISC_FLAPPY_BIRD = disc("flappy_bird", ChatFormatting.YELLOW);
    public static final Registrar.Entry<Item> GAME_DISC_SLIME = disc("slime", ChatFormatting.DARK_GREEN);
    public static final Registrar.Entry<Item> GAME_DISC_BLOCKTRIS = disc("blocktris", ChatFormatting.BLUE);
    public static final Registrar.Entry<Item> GAME_DISC_TNT_SWEEPER = disc("tnt_sweeper", ChatFormatting.RED);
    public static final Registrar.Entry<Item> GAME_DISC_PONG = disc("pong", ChatFormatting.WHITE);
    public static final Registrar.Entry<Item> GAME_DISC_FROGGIE = disc("froggie", ChatFormatting.GREEN);
    public static final Registrar.Entry<Item> GAME_DISC_RABBIT = disc("rabbit", ChatFormatting.GOLD);

    // Ingredients
    public static final Registrar.Entry<Item> REDSTONE_CIRCUIT = item("redstone_circuit", Item::new);
    public static final Registrar.Entry<Item> PROCESSOR = item("processor", Item::new);
    public static final Registrar.Entry<Item> BATTERY = item("battery", Item::new);
    public static final Registrar.Entry<Item> DISPLAY = item("display", Item::new);
    public static final Registrar.Entry<Item> CONTROL_PAD = item("control_pad", Item::new);

    private static Registrar.Entry<Item> disc(String game, ChatFormatting color) {
        return item("game_disc_" + game, prop -> new GameDiscItem(prop.rarity(Rarity.RARE),
                Component.translatable("gamediscs." + game).withStyle(color)));
    }

    private static Registrar.Entry<Item> item(String name, Function<Item.Properties, Item> factory) {
        return ITEMS.add(name, id -> factory.apply(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));
    }
}
