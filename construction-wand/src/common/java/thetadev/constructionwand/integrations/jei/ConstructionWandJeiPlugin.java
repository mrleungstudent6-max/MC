//#if JEI
package thetadev.constructionwand.integrations.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import thetadev.constructionwand.ConstructionWand;
import thetadev.constructionwand.client.ClientHooks;
import thetadev.constructionwand.config.ConfigClient;
import thetadev.constructionwand.config.ConfigServer;
import thetadev.constructionwand.items.ModItems;

@JeiPlugin
public class ConstructionWandJeiPlugin implements IModPlugin
{
    private static final Identifier PLUGIN_ID = ConstructionWand.loc(ConstructionWand.MODID);
    private static final String BASE_KEY = ConstructionWand.MODID + ".description.";
    private static final String BASE_KEY_ITEM = "item." + ConstructionWand.MODID + ".";

    @Override
    public Identifier getPluginUid() {
        return PLUGIN_ID;
    }

    private static Component keyComboComponent(boolean shiftOpt, Component optkeyComponent) {
        String key = shiftOpt ? "sneak_opt" : "sneak";
        return Component.translatable(BASE_KEY + "key." + key, optkeyComponent).withStyle(ChatFormatting.BLUE);
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        Component optkeyComponent = ClientHooks.optKeyName().copy().withStyle(ChatFormatting.BLUE);
        Component wandModeComponent = keyComboComponent(ConfigClient.SHIFTOPT_MODE.get(), optkeyComponent);
        Component wandGuiComponent = keyComboComponent(ConfigClient.SHIFTOPT_GUI.get(), optkeyComponent);

        for(Item wand : ModItems.wands()) {
            ConfigServer.WandProperties wandProperties = ConfigServer.getWandProperties(wand);

            String durabilityKey = wand == ModItems.WAND_INFINITY ? "unlimited" : "limited";
            Component durabilityComponent = Component.translatable(BASE_KEY + "durability." + durabilityKey, wandProperties.getDurability());

            registration.addIngredientInfo(new ItemStack(wand), VanillaTypes.ITEM_STACK,
                    Component.translatable(BASE_KEY + "wand",
                            Component.translatable(BASE_KEY_ITEM + BuiltInRegistries.ITEM.getKey(wand).getPath()),
                            wandProperties.getLimit(), durabilityComponent, optkeyComponent, wandModeComponent, wandGuiComponent)
            );
        }

        for(Item core : ModItems.cores()) {
            registration.addIngredientInfo(new ItemStack(core), VanillaTypes.ITEM_STACK,
                    Component.translatable(BASE_KEY + BuiltInRegistries.ITEM.getKey(core).getPath())
                            .append("\n\n")
                            .append(Component.translatable(BASE_KEY + "core", wandModeComponent))
            );
        }
    }
}
//#endif
