package dev.kosmx.playerAnim.mixin;

import dev.kosmx.playerAnim.core.impl.AnimationProcessor;
import dev.kosmx.playerAnim.impl.IMutableModel;
import dev.kosmx.playerAnim.impl.IUpperPartHelper;
import dev.kosmx.playerAnim.impl.animation.AnimationApplier;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Function;

@Mixin(HumanoidModel.class)
public abstract class BipedEntityModelMixin implements IMutableModel {

    @Shadow @Final public ModelPart head;
    @Shadow @Final public ModelPart hat;
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;

    @Unique
    @NotNull
    private AnimationProcessor playerAnimator$animation = AnimationApplier.EMPTY;

    @Inject(method = "<init>(Lnet/minecraft/client/model/geom/ModelPart;Ljava/util/function/Function;)V", at = @At("RETURN"))
    private void initBend(ModelPart modelPart, Function<Identifier, RenderType> function, CallbackInfo ci) {
        ((IUpperPartHelper) (Object) rightArm).playerAnimator$setUpperPart(true);
        ((IUpperPartHelper) (Object) leftArm).playerAnimator$setUpperPart(true);
        ((IUpperPartHelper) (Object) head).playerAnimator$setUpperPart(true);
        ((IUpperPartHelper) (Object) hat).playerAnimator$setUpperPart(true);
    }

    @Override
    public void playerAnimator$setAnimation(@NotNull AnimationProcessor emoteSupplier) {
        this.playerAnimator$animation = emoteSupplier;
    }

    @Override
    public @NotNull AnimationProcessor playerAnimator$getAnimation() {
        return this.playerAnimator$animation;
    }
}
