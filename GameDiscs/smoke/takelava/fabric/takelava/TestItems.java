package takelava;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.*;
import net.minecraft.resources.*;
import net.minecraft.world.item.Item;

/** Only the items of takelava that the recipes use, to test versions for which the real mod is not at hand */
public class TestItems implements net.fabricmc.api.ModInitializer {
    static final String[] ITEMS = {"strongmetal", "strong_copper", "silicon_crystal", "platinum_nugget"};

    @Override
    public void onInitialize() {
        for (String name : ITEMS) {
            var key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("takelava", name));
            Registry.register(BuiltInRegistries.ITEM, key, new Item(new Item.Properties().setId(key)));
        }
    }
}
