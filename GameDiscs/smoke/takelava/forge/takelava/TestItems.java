package takelava;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/** Only the items of takelava that the recipes use, to test versions for which the real mod is not at hand */
@Mod("takelava")
public class TestItems {
    static final String[] ITEMS = {"strongmetal", "strong_copper", "silicon_crystal", "platinum_nugget"};

    public TestItems(FMLJavaModLoadingContext context) {
        RegisterEvent.getBus(context.getModBusGroup()).addListener(TestItems::register);
    }

    private static void register(RegisterEvent event) {
        event.register(Registries.ITEM, helper -> {
            for (String name : ITEMS) {
                var key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("takelava", name));
                helper.register(key, new Item(new Item.Properties().setId(key)));
            }
        });
    }
}
