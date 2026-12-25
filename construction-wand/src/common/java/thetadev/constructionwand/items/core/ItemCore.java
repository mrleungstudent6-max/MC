package thetadev.constructionwand.items.core;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
//#if MC >= 12105
import net.minecraft.world.item.component.TooltipDisplay;
//#endif
import thetadev.constructionwand.ConstructionWand;
import thetadev.constructionwand.api.IWandCore;

import java.util.List;
import java.util.function.Consumer;

public abstract class ItemCore extends Item implements IWandCore
{
    public ItemCore(Properties properties) {
        super(properties);
    }

    @Override
    //#if MC >= 12105
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        addTooltip(lines);
    }
    //#else
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        addTooltip(lines::add);
    }
    //#endif

    private void addTooltip(Consumer<Component> lines) {
        lines.accept(Component.translatable(ConstructionWand.MODID + ".option.cores." + getRegistryName() + ".desc")
                .withStyle(ChatFormatting.GRAY));
        lines.accept(Component.translatable(ConstructionWand.MODID + ".tooltip.core_tip").withStyle(ChatFormatting.AQUA));
    }
}
