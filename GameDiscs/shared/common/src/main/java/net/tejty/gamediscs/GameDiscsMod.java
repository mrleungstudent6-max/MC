package net.tejty.gamediscs;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.Identifier;
import net.tejty.gamediscs.component.DataComponentRegistry;
import net.tejty.gamediscs.item.ItemRegistry;
import net.tejty.gamediscs.sounds.SoundRegistry;
import net.tejty.gamediscs.util.Registrar;
import net.tejty.gamediscs.util.creativetab.CreativeTabs;
import org.slf4j.Logger;

import java.util.List;

/**
 * Loader independent part of the mod. The loader entrypoints register everything in {@link #REGISTRARS}.
 */
public class GameDiscsMod {
    public static final String MOD_ID = "gamediscs";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final List<Registrar<?>> REGISTRARS = List.of(
            DataComponentRegistry.COMPONENTS, SoundRegistry.SOUND_EVENTS, ItemRegistry.ITEMS, CreativeTabs.CREATIVE_MODE_TABS);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
