package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.blockentity.TheEndPortalRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.TheEndPortalBlockEntity;
import org.joml.Matrix4f;

/** Vanilla renders the top and the bottom in this version; this adds the sides at the edge of a portal. */
@Mixin(TheEndPortalRenderer.class)
public abstract class TheEndPortalRendererMixin {
	@Shadow
	protected abstract float getOffsetUp();

	@Shadow
	protected abstract float getOffsetDown();

	@Inject(method = "renderCube", at = @At("TAIL"))
	private void randompatches$sides(TheEndPortalBlockEntity portal, Matrix4f pose, VertexConsumer buffer, CallbackInfo info) {
		Level level = portal.getLevel();
		if (level == null || !portal.getBlockState().is(Blocks.END_PORTAL) || !RandomPatches.config().clientBugFixes.fixEndPortalsOnlyRenderingFromAbove) return;
		float down = getOffsetDown(), up = getOffsetUp();
		for (Direction side : Direction.Plane.HORIZONTAL) {
			if (level.getBlockState(portal.getBlockPos().relative(side)).is(Blocks.END_PORTAL)) continue;
			switch (side) {
				case SOUTH -> randompatches$face(pose, buffer, 0, 1, down, up, 1, 1, 1, 1);
				case NORTH -> randompatches$face(pose, buffer, 0, 1, up, down, 0, 0, 0, 0);
				case EAST -> randompatches$face(pose, buffer, 1, 1, up, down, 0, 1, 1, 0);
				default -> randompatches$face(pose, buffer, 0, 0, down, up, 0, 1, 1, 0);
			}
		}
	}

	@Unique
	private static void randompatches$face(Matrix4f pose, VertexConsumer buffer, float x0, float x1, float y0, float y1, float z0, float z1, float z2, float z3) {
		buffer.addVertex(pose, x0, y0, z0);
		buffer.addVertex(pose, x1, y0, z1);
		buffer.addVertex(pose, x1, y1, z2);
		buffer.addVertex(pose, x0, y1, z3);
	}
}
