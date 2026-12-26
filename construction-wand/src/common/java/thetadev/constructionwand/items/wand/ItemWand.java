package thetadev.constructionwand.items.wand;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//#if MC < 12102
import net.minecraft.world.InteractionResultHolder;
//#endif
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
//#if MC >= 12105
import net.minecraft.world.item.component.TooltipDisplay;
//#endif
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import thetadev.constructionwand.ConstructionWand;
import thetadev.constructionwand.api.IWandCore;
import thetadev.constructionwand.basics.WandUtil;
import thetadev.constructionwand.basics.option.IOption;
import thetadev.constructionwand.basics.option.WandOptions;
import thetadev.constructionwand.client.ClientHooks;
import thetadev.constructionwand.wand.WandJob;

import java.util.List;
import java.util.function.Consumer;

public abstract class ItemWand extends Item
{
    public ItemWand(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        InteractionHand hand = context.getHand();
        Level world = context.getLevel();

        if(world.isClientSide() || player == null) return InteractionResult.FAIL;

        ItemStack stack = player.getItemInHand(hand);

        if(player.isCrouching() && ConstructionWand.instance.undoHistory.isUndoActive(player)) {
            return ConstructionWand.instance.undoHistory.undo(player, world, context.getClickedPos()) ? InteractionResult.SUCCESS : InteractionResult.FAIL;
        }
        else {
            WandJob job = getWandJob(player, world, new BlockHitResult(context.getClickLocation(), context.getClickedFace(), context.getClickedPos(), false), stack);
            return job.doIt() ? InteractionResult.SUCCESS : InteractionResult.FAIL;
        }
    }

    @Override
    //#if MC >= 12102
    public InteractionResult use(Level world, Player player, InteractionHand hand) {
        return useInAir(world, player, player.getItemInHand(hand)) ? InteractionResult.SUCCESS : InteractionResult.FAIL;
    }
    //#else
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        return useInAir(world, player, stack) ? InteractionResultHolder.success(stack) : InteractionResultHolder.fail(stack);
    }
    //#endif

    private boolean useInAir(Level world, Player player, ItemStack stack) {
        if(world.isClientSide()) {
            // Sneak+(OPT)+Right click: open option screen
            if(player.isCrouching()) ClientHooks.tryOpenWandScreen(player, stack);
            return false;
        }
        if(player.isCrouching()) return false;

        // Right click: Place angel block
        return getWandJob(player, world, BlockHitResult.miss(player.getLookAngle(),
                WandUtil.fromVector(player.getLookAngle()), player.blockPosition()), stack).doIt();
    }

    public static WandJob getWandJob(Player player, Level world, BlockHitResult rayTraceResult, ItemStack wand) {
        WandJob wandJob = new WandJob(player, world, rayTraceResult, wand);
        wandJob.getSnapshots();

        return wandJob;
    }

    public int remainingDurability(ItemStack stack) {
        return Integer.MAX_VALUE;
    }

    @Override
    //#if MC >= 12105
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        addTooltip(stack, lines);
    }
    //#else
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        addTooltip(stack, lines::add);
    }
    //#endif

    private static void addTooltip(ItemStack itemstack, Consumer<Component> lines) {
        WandOptions options = new WandOptions(itemstack);
        int limit = options.cores.get().getWandAction().getLimit(itemstack);

        String langTooltip = ConstructionWand.MODID + ".tooltip.";

        // +SHIFT tooltip: show all options + installed cores
        if(ConstructionWand.instance.platform.isClient() && ClientHooks.hasShiftDown()) {
            for(int i = 1; i < options.allOptions.length; i++) {
                IOption<?> opt = options.allOptions[i];
                lines.accept(Component.translatable(opt.getKeyTranslation()).withStyle(ChatFormatting.AQUA)
                        .append(Component.translatable(opt.getValueTranslation()).withStyle(ChatFormatting.GRAY))
                );
            }
            lines.accept(Component.literal(""));
            lines.accept(Component.translatable(langTooltip + "cores").withStyle(ChatFormatting.GRAY));

            for(IWandCore core : options.cores.getUpgrades()) {
                lines.accept(Component.translatable(options.cores.getKeyTranslation() + "." + core.getRegistryName().toString()));
            }
        }
        // Default tooltip: show block limit + active wand core
        else {
            IOption<?> opt = options.allOptions[0];
            lines.accept(Component.translatable(langTooltip + "blocks", limit).withStyle(ChatFormatting.GRAY));
            lines.accept(Component.translatable(opt.getKeyTranslation()).withStyle(ChatFormatting.AQUA)
                    .append(Component.translatable(opt.getValueTranslation()).withStyle(ChatFormatting.WHITE)));
            lines.accept(Component.translatable(langTooltip + "shift").withStyle(ChatFormatting.AQUA));
        }
    }

    public static void optionMessage(Player player, IOption<?> option) {
        Component message = Component.translatable(option.getKeyTranslation()).withStyle(ChatFormatting.AQUA)
                .append(Component.translatable(option.getValueTranslation()).withStyle(ChatFormatting.WHITE))
                .append(Component.literal(" - ").withStyle(ChatFormatting.GRAY))
                .append(Component.translatable(option.getDescTranslation()).withStyle(ChatFormatting.WHITE));
        //#if MC >= 260100
        player.sendOverlayMessage(message);
        //#else
        player.displayClientMessage(message, true);
        //#endif
    }
}
