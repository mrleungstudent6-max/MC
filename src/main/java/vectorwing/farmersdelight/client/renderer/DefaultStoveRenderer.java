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
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import vectorwing.farmersdelight.common.block.StoveBlock;
import vectorwing.farmersdelight.common.block.entity.AbstractStoveBlockEntity;

import java.util.ArrayList;
import java.util.List;

public class DefaultStoveRenderer<T extends AbstractStoveBlockEntity> implements BlockEntityRenderer<T, DefaultStoveRenderer.StoveRenderState>
{
	private static final float SIZE = 0.375F;

	private final ItemModelResolver itemModelResolver;

	public DefaultStoveRenderer(BlockEntityRendererProvider.Context context) {
		this.itemModelResolver = context.itemModelResolver();
	}

	public static class StoveRenderState extends BlockEntityRenderState
	{
		public Direction facing = Direction.NORTH;
		public List<ItemStackRenderState> items = new ArrayList<>();
		public List<Vec2> offsets = new ArrayList<>();
	}

	@Override
	public StoveRenderState createRenderState() {
		return new StoveRenderState();
	}

	@Override
	public void extractRenderState(T stove, StoveRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(stove, state, partialTicks, cameraPosition, breakProgress);
		state.facing = stove.getBlockState().getValue(StoveBlock.FACING).getOpposite();
		state.items = new ArrayList<>();
		state.offsets = new ArrayList<>();
		var items = stove.getItems();
		int seed = (int) stove.getBlockPos().asLong();
		for (int i = 0; i < items.getSlots(); ++i) {
			ItemStack stack = items.getStackInSlot(i);
			ItemStackRenderState itemState = new ItemStackRenderState();
			if (!stack.isEmpty()) {
				this.itemModelResolver.updateForTopItem(itemState, stack, ItemDisplayContext.FIXED, stove.getLevel(), null, seed + i);
			}
			state.items.add(itemState);
			state.offsets.add(stove.getStoveItemOffset(i));
		}
	}

	@Override
	public void submit(StoveRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		for (int i = 0; i < state.items.size(); ++i) {
			ItemStackRenderState itemState = state.items.get(i);
			if (itemState.isEmpty()) continue;
			poseStack.pushPose();
			// Center item above the stove
			poseStack.translate(0.5D, 1.02D, 0.5D);
			// Rotate item to face the stove's front side
			poseStack.rotateDegrees(Axis.YP, -state.facing.toYRot());
			// Rotate item flat on the stove. Use X and Y from now on
			poseStack.rotateDegrees(Axis.XP, 90.0F);
			// Neatly align items according to their index
			Vec2 itemOffset = state.offsets.get(i);
			poseStack.translate(itemOffset.x, itemOffset.y, 0.0D);
			poseStack.scale(SIZE, SIZE, SIZE);
			// TODO(verify): upstream lit the item with the light of the block above the stove; state.lightCoords is the stove's own light.
			itemState.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
		}
	}
}
