package vectorwing.farmersdelight.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import vectorwing.farmersdelight.common.block.CuttingBoardBlock;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;
import vectorwing.farmersdelight.common.tag.ModTags;

public class CuttingBoardRenderer implements BlockEntityRenderer<CuttingBoardBlockEntity, CuttingBoardRenderer.CuttingBoardRenderState>
{
	private final ItemModelResolver itemModelResolver;
	private final RandomSource random = RandomSource.create();

	public CuttingBoardRenderer(BlockEntityRendererProvider.Context context) {
		this.itemModelResolver = context.itemModelResolver();
	}

	public static class CuttingBoardRenderState extends BlockEntityRenderState
	{
		public Direction facing = Direction.NORTH;
		public ItemStackRenderState item = new ItemStackRenderState();
		public int modelCount = 0;
		public int seed = 187;
		public boolean carved = false;
		public boolean flat = false;
		public float carvedAngle = 180.0F;
	}

	@Override
	public CuttingBoardRenderState createRenderState() {
		return new CuttingBoardRenderState();
	}

	@Override
	public void extractRenderState(CuttingBoardBlockEntity board, CuttingBoardRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(board, state, partialTicks, cameraPosition, breakProgress);
		state.item = new ItemStackRenderState();
		state.modelCount = 0;
		ItemStack stack = board.getStoredItem();
		if (stack.isEmpty()) return;
		state.facing = board.getBlockState().getValue(CuttingBoardBlock.FACING).getOpposite();
		state.seed = BuiltInRegistries.ITEM.getId(stack.getItem()) + stack.getDamageValue();
		state.modelCount = getModelCount(stack);
		state.carved = board.isItemCarvingBoard();
		this.itemModelResolver.updateForTopItem(state.item, stack, ItemDisplayContext.FIXED, board.getLevel(), null, (int) board.getBlockPos().asLong());
		// Upstream: isGui3d() of the FIXED model and not flat-on-board tag => render as a block
		state.flat = !(state.item.usesBlockLight() && !stack.is(ModTags.Items.FLAT_ON_CUTTING_BOARD));
		Item tool = stack.getItem();
		if (stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.HOES)) {
			state.carvedAngle = 225.0F;
		} else if (tool instanceof TridentItem) {
			state.carvedAngle = 135.0F;
		} else {
			state.carvedAngle = 180.0F;
		}
	}

	@Override
	public void submit(CuttingBoardRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.item.isEmpty()) return;
		this.random.setSeed(state.seed);
		for (int i = 0; i < state.modelCount; i++) {
			poseStack.pushPose();
			float xOffset = state.modelCount == 1 ? 0 : (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F * 0.5F;
			float zOffset = state.modelCount == 1 ? 0 : (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F * 0.5F;
			float yaw = -state.facing.toYRot();
			if (state.carved) {
				poseStack.translate(0.5D, 0.23D, 0.5D);
				poseStack.rotateDegrees(Axis.YP, yaw + 180);
				poseStack.rotateDegrees(Axis.ZP, state.carvedAngle);
				poseStack.scale(0.6F, 0.6F, 0.6F);
			} else if (!state.flat) {
				poseStack.translate(0.5D + xOffset, 0.27D + 0.03 * (i + 1), 0.5D + zOffset);
				poseStack.rotateDegrees(Axis.YP, yaw);
				poseStack.scale(0.8F, 0.8F, 0.8F);
			} else {
				poseStack.translate(0.5D + xOffset, 0.08D + 0.03 * (i + 1), 0.5D + zOffset);
				poseStack.rotateDegrees(Axis.YP, yaw);
				poseStack.rotateDegrees(Axis.XP, 90.0F);
				poseStack.scale(0.6F, 0.6F, 0.6F);
			}
			state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
		}
	}

	protected static int getModelCount(ItemStack stack) {
		int modelCount = 1;
		if (stack.getCount() > 1) {
			modelCount += Mth.ceil(((float) stack.getCount() / stack.getMaxStackSize()) * 4);
		}
		return modelCount;
	}
}
