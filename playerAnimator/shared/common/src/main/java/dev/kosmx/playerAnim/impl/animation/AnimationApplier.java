package dev.kosmx.playerAnim.impl.animation;


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.kosmx.playerAnim.api.PartKey;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.core.impl.AnimationProcessor;
import dev.kosmx.playerAnim.core.util.MathHelper;
import dev.kosmx.playerAnim.core.util.Vec3f;
import dev.kosmx.playerAnim.impl.RenderCompat;
import net.minecraft.client.model.geom.ModelPart;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AnimationApplier extends AnimationProcessor {
    public AnimationApplier(@Nullable IAnimation animation) {
        super(animation);
    }

    private float lastTickDelta = 0;

    @Override
    public void setTickDelta(float tickDelta) {
        this.lastTickDelta = tickDelta;
        super.setTickDelta(tickDelta);
    }

    /**
     * Same as {@link #setTickDelta(float)}, but does nothing if the animation is already set up for this partial tick
     */
    @ApiStatus.Internal
    public void ensureTickDelta(float tickDelta) {
        if (this.lastTickDelta != tickDelta) this.setTickDelta(tickDelta);
    }

    public void updatePart(@NotNull PartKey partKey, ModelPart part) {
        Vec3f pos = this.get3DTransform(partKey, TransformType.POSITION, new Vec3f(part.x, part.y, part.z));
        part.x = pos.getX();
        part.y = pos.getY();
        part.z = pos.getZ();
        Vec3f rot = this.get3DTransform(partKey, TransformType.ROTATION, new Vec3f( // clamp guards
                MathHelper.clampToRadian(part.xRot),
                MathHelper.clampToRadian(part.yRot),
                MathHelper.clampToRadian(part.zRot)));
        part.setRotation(rot.getX(), rot.getY(), rot.getZ());
        Vec3f scale = this.get3DTransform(partKey, TransformType.SCALE,
                new Vec3f(part.xScale, part.yScale, part.zScale)
        );
        part.xScale = scale.getX();
        part.yScale = scale.getY();
        part.zScale = scale.getZ();
    }

    /**
     * Apply the transformation of a held item
     */
    @ApiStatus.Internal
    public void transformItem(@NotNull PartKey itemKey, PoseStack matrices) {
        Vec3f scale = this.get3DTransform(itemKey, TransformType.SCALE, Vec3f.ONE);
        Vec3f rot = this.get3DTransform(itemKey, TransformType.ROTATION, Vec3f.ZERO);
        Vec3f pos = this.get3DTransform(itemKey, TransformType.POSITION, Vec3f.ZERO).scale(1/16f);

        matrices.scale(scale.getX(), scale.getY(), scale.getZ());
        matrices.translate(pos.getX(), pos.getY(), pos.getZ());

        RenderCompat.rotate(matrices, Axis.ZP.rotation(rot.getZ()));    //roll
        RenderCompat.rotate(matrices, Axis.YP.rotation(rot.getY()));    //pitch
        RenderCompat.rotate(matrices, Axis.XP.rotation(rot.getX()));    //yaw
    }

    public static final @NotNull AnimationApplier EMPTY = new AnimationApplier(null);
}
