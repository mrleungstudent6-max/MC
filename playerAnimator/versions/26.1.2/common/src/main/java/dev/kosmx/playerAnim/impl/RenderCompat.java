package dev.kosmx.playerAnim.impl;

import com.mojang.blaze3d.vertex.PoseStack;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Quaternionf;

/**
 * Minecraft methods with a different name in other versions
 */
@ApiStatus.Internal
public final class RenderCompat {
    private RenderCompat() {}

    public static void rotate(PoseStack poseStack, Quaternionf rotation) {
        poseStack.mulPose(rotation);
    }
}
