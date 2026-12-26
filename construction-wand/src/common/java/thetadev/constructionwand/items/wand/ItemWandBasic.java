package thetadev.constructionwand.items.wand;

import net.minecraft.world.item.ItemStack;
//#if MC < 12102
import net.minecraft.world.item.Tier;
//#endif
import thetadev.constructionwand.config.ConfigServer;

public class ItemWandBasic extends ItemWand
{
    private final ConfigServer.WandProperties wandProperties;

    //#if MC >= 12102
    public ItemWandBasic(Properties properties, ConfigServer.WandProperties wandProperties) {
        super(properties.durability(wandProperties.defDurability));
        this.wandProperties = wandProperties;
    }
    //#else
    private final Tier tier;

    public ItemWandBasic(Properties properties, ConfigServer.WandProperties wandProperties, Tier tier) {
        super(properties.durability(wandProperties.defDurability));
        this.wandProperties = wandProperties;
        this.tier = tier;
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return tier.getRepairIngredient().test(repair);
    }
    //#endif

    /** Applied by ItemStackMixin, as the default component can't follow the config */
    public int getConfiguredDurability() {
        return wandProperties.getDurability();
    }

    @Override
    public int remainingDurability(ItemStack stack) {
        // Stacks made unbreakable (commands, other mods) never run out
        if(!stack.isDamageableItem()) return Integer.MAX_VALUE;
        return stack.getMaxDamage() - stack.getDamageValue();
    }
}
