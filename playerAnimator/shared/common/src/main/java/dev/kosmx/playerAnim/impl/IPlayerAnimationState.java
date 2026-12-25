package dev.kosmx.playerAnim.impl;

import dev.kosmx.playerAnim.impl.animation.AnimationApplier;
import org.jetbrains.annotations.NotNull;

/**
 * Extension of AvatarRenderState
 * <p>
 * Rendering is deferred: the state is extracted first, submitted later and the model is only posed when it is drawn.
 * Everything that depends on the player or on the current render pass has to be stored here while extracting.
 */
public interface IPlayerAnimationState {

    boolean playerAnimator$isLocalPlayer();
    void playerAnimator$setLocalPlayer(boolean value);

    boolean playerAnimator$isCameraEntity();
    void playerAnimator$setCameraEntity(boolean value);

    /**
     * @return true if this state is the player's own body, drawn in first person because of
     * {@link dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode#THIRD_PERSON_MODEL}
     */
    boolean playerAnimator$isFirstPersonPass();
    void playerAnimator$setFirstPersonPass(boolean value);

    /**
     * @param tickDelta partial tick this state was extracted with
     */
    void playerAnimator$setAnimationApplier(@NotNull AnimationApplier value, float tickDelta);

    /**
     * @return animation of the player, set to the partial tick of this state. Never null, but it may be inactive
     */
    @NotNull AnimationApplier playerAnimator$getAnimationApplier();
}
