package thetadev.constructionwand.crafting;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
//#if MC < 12102
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
//#endif
//#if MC >= 260100
import com.mojang.serialization.MapCodec;
import net.minecraft.network.codec.StreamCodec;
//#endif
import net.minecraft.world.level.Level;
import thetadev.constructionwand.api.IWandUpgrade;
import thetadev.constructionwand.basics.option.WandOptions;
import thetadev.constructionwand.config.ConfigServer;
import thetadev.constructionwand.items.wand.ItemWand;

public class RecipeWandUpgrade extends CustomRecipe
{
    //#if MC >= 260100
    private static final RecipeWandUpgrade INSTANCE = new RecipeWandUpgrade();
    public static final RecipeSerializer<RecipeWandUpgrade> SERIALIZER =
            new RecipeSerializer<>(MapCodec.unit(INSTANCE), StreamCodec.unit(INSTANCE));
    //#elseif MC >= 12102
    public static final RecipeSerializer<RecipeWandUpgrade> SERIALIZER = new CustomRecipe.Serializer<>(RecipeWandUpgrade::new);
    //#else
    public static final RecipeSerializer<RecipeWandUpgrade> SERIALIZER = new SimpleCraftingRecipeSerializer<>(RecipeWandUpgrade::new);
    //#endif

    //#if MC < 260100
    public RecipeWandUpgrade(CraftingBookCategory category) {
        super(category);
    }
    //#endif

    @Override
    public boolean matches(CraftingInput inv, Level worldIn) {
        ItemStack wand = null;
        IWandUpgrade upgrade = null;

        for(int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getItem(i);
            if(!stack.isEmpty()) {
                if(wand == null && stack.getItem() instanceof ItemWand) wand = stack;
                else if(upgrade == null && stack.getItem() instanceof IWandUpgrade)
                    upgrade = (IWandUpgrade) stack.getItem();
                else return false;
            }
        }

        if(wand == null || upgrade == null) return false;
        return !new WandOptions(wand).hasUpgrade(upgrade) && ConfigServer.getWandProperties(wand.getItem()).isUpgradeable();
    }

    @Override
    //#if MC >= 260100
    public ItemStack assemble(CraftingInput inv) {
    //#else
    public ItemStack assemble(CraftingInput inv, HolderLookup.Provider registries) {
    //#endif
        ItemStack wand = null;
        IWandUpgrade upgrade = null;

        for(int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getItem(i);
            if(!stack.isEmpty()) {
                if(stack.getItem() instanceof ItemWand) wand = stack;
                else if(stack.getItem() instanceof IWandUpgrade) upgrade = (IWandUpgrade) stack.getItem();
            }
        }

        if(wand == null || upgrade == null) return ItemStack.EMPTY;

        ItemStack newWand = wand.copy();
        new WandOptions(newWand).addUpgrade(upgrade);
        return newWand;
    }

    //#if MC < 12102
    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }
    //#endif

    @Override
    public RecipeSerializer<RecipeWandUpgrade> getSerializer() {
        return SERIALIZER;
    }
}
