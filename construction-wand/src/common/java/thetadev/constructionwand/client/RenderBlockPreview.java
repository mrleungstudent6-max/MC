package thetadev.constructionwand.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import thetadev.constructionwand.basics.WandUtil;
import thetadev.constructionwand.config.ConfigClient;
import thetadev.constructionwand.items.wand.ItemWand;
import thetadev.constructionwand.wand.WandJob;

import java.util.Set;

/** Decides which blocks get an outline. The drawing is done by LevelRendererMixin. */
public final class RenderBlockPreview
{
    /** ARGB, 40% opacity */
    public static final int COLOR_PLACE = 0x66000000;
    public static final int COLOR_UNDO = 0x6600FF00;
    /** The inventory may change while looking at the same block */
    private static final int MAX_AGE = 10;

    public record Preview(Set<BlockPos> blocks, int color) {}

    public static Set<BlockPos> undoBlocks;

    private static WandJob wandJob;
    private static ItemStack wandCopy = ItemStack.EMPTY;
    private static long jobTime;

    private RenderBlockPreview() {
    }

    /** Returns null if the vanilla block outline should be drawn */
    public static Preview get() {
        Minecraft mc = Minecraft.getInstance();
        if(!(mc.hitResult instanceof BlockHitResult rtr) || rtr.getType() != HitResult.Type.BLOCK) return null;
        if(!(mc.getCameraEntity() instanceof Player player)) return null;

        ItemStack wand = WandUtil.holdingWand(player);
        if(wand == null) return null;

        Set<BlockPos> blocks;
        int color;

        if(!(player.isCrouching() && ClientHooks.isOptKeyDown())) {
            if(!ConfigClient.SHOW_PREVIEW.get()) return null;

            // Use cached wandJob for previews of the same target pos/dir
            // Exception: always update if blockCount < 2 to prevent 1-block previews when block updates
            // from the last placement are lagging
            long time = player.level().getGameTime();
            if(wandJob == null || wandJob.world != player.level() || !compareRTR(wandJob.rayTraceResult, rtr)
                    || wandJob.blockCount() < 2 || Math.abs(time - jobTime) >= MAX_AGE || !ItemStack.matches(wandCopy, wand)) {
                wandJob = ItemWand.getWandJob(player, player.level(), rtr, wand);
                wandCopy = wand.copy();
                jobTime = time;
            }
            blocks = wandJob.getBlockPositions();
            color = COLOR_PLACE;
        }
        else {
            if(!ConfigClient.SHOW_UNDO_PREVIEW.get()) return null;
            blocks = undoBlocks;
            color = COLOR_UNDO;
        }

        return blocks == null || blocks.isEmpty() ? null : new Preview(blocks, color);
    }

    public static void reset() {
        wandJob = null;
        wandCopy = ItemStack.EMPTY;
        undoBlocks = null;
    }

    private static boolean compareRTR(BlockHitResult rtr1, BlockHitResult rtr2) {
        return rtr1.getBlockPos().equals(rtr2.getBlockPos()) && rtr1.getDirection().equals(rtr2.getDirection());
    }
}
