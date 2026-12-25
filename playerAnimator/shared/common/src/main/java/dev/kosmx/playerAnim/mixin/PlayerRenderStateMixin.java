package dev.kosmx.playerAnim.mixin;

import dev.kosmx.playerAnim.impl.IPlayerAnimationState;
import dev.kosmx.playerAnim.impl.animation.AnimationApplier;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
public class PlayerRenderStateMixin implements IPlayerAnimationState {
    @Unique
    private boolean playerAnimator$isLocalPlayer = false;

    @Unique
    private boolean playerAnimator$isCameraEntity = false;

    @Unique
    private boolean playerAnimator$isFirstPersonPass = false;

    @Unique
    private float playerAnimator$tickDelta = 0;

    @Unique
    private AnimationApplier playerAnimator$animationApplier = AnimationApplier.EMPTY;

    @Override
    public boolean playerAnimator$isLocalPlayer() {
        return playerAnimator$isLocalPlayer;
    }

    @Override
    public void playerAnimator$setLocalPlayer(boolean value) {
        playerAnimator$isLocalPlayer = value;
    }

    @Override
    public boolean playerAnimator$isCameraEntity() {
        return playerAnimator$isCameraEntity;
    }

    @Override
    public void playerAnimator$setCameraEntity(boolean value) {
        playerAnimator$isCameraEntity = value;
    }

    @Override
    public boolean playerAnimator$isFirstPersonPass() {
        return playerAnimator$isFirstPersonPass;
    }

    @Override
    public void playerAnimator$setFirstPersonPass(boolean value) {
        playerAnimator$isFirstPersonPass = value;
    }

    @Override
    public void playerAnimator$setAnimationApplier(@NotNull AnimationApplier value, float tickDelta) {
        playerAnimator$animationApplier = value;
        playerAnimator$tickDelta = tickDelta;
    }

    @Override
    public @NotNull AnimationApplier playerAnimator$getAnimationApplier() {
        // The same player can be extracted more than once in a frame (world, inventory) with different partial ticks
        playerAnimator$animationApplier.ensureTickDelta(playerAnimator$tickDelta);
        return playerAnimator$animationApplier;
    }
}
