package dev.kosmx.playerAnim.demo;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import dev.kosmx.playerAnim.api.IPlayable;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonConfiguration;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.api.layered.modifier.AbstractFadeModifier;
import dev.kosmx.playerAnim.api.layered.modifier.MirrorModifier;
import dev.kosmx.playerAnim.api.layered.modifier.SpeedModifier;
import dev.kosmx.playerAnim.core.util.Ease;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.jetbrains.annotations.ApiStatus;

import java.lang.ref.WeakReference;
import java.util.List;

/**
 * Client command to play the built-in demo animations: <code>/playeranimator (name) [mirror|slow]</code>, <code>/playeranimator stop</code>
 * <br>
 * Nothing is added to the player until the command is used. Only the player who uses it sees the animation.
 */
@ApiStatus.Internal
public final class DemoCommand {
    private static final List<String> ANIMATIONS = List.of("wave", "dance", "flip", "slash", "cheer", "sit", "cast");
    private static final SimpleCommandExceptionType NOT_LOADED = new SimpleCommandExceptionType(new LiteralMessage("This demo animation is not loaded"));

    private static WeakReference<LocalPlayer> owner = new WeakReference<>(null);
    private static ModifierLayer<IAnimation> layer;

    private DemoCommand() {}

    public static <S> void register(CommandDispatcher<S> dispatcher) {
        LiteralArgumentBuilder<S> root = LiteralArgumentBuilder.literal("playeranimator");
        for (String name : ANIMATIONS) {
            root.then(LiteralArgumentBuilder.<S>literal(name)
                    .executes(context -> play(name, false, false))
                    .then(LiteralArgumentBuilder.<S>literal("mirror").executes(context -> play(name, true, false)))
                    .then(LiteralArgumentBuilder.<S>literal("slow").executes(context -> play(name, false, true))));
        }
        root.then(LiteralArgumentBuilder.<S>literal("stop").executes(context -> stop()));
        dispatcher.register(root);
    }

    private static int play(String name, boolean mirror, boolean slow) throws CommandSyntaxException {
        IPlayable playable = PlayerAnimationRegistry.getModAnimations("playeranimator").get("demo_" + name);
        LocalPlayer player = Minecraft.getInstance().player;
        if (playable == null || player == null) throw NOT_LOADED.create();

        var animation = playable.playAnimation();
        if (name.equals("slash") || name.equals("cast")) { // The arms are in front of the camera only in these
            animation.setFirstPersonMode(FirstPersonMode.THIRD_PERSON_MODEL);
            animation.setFirstPersonConfiguration(new FirstPersonConfiguration(true, true, true, true).setShowArmor(true));
        }
        // The modifiers are around the animation, so the previous one keeps its own while fading out
        ModifierLayer<IAnimation> modified = new ModifierLayer<>(animation);
        if (mirror) modified.addModifierLast(new MirrorModifier());
        if (slow) modified.addModifierLast(new SpeedModifier(0.5f));
        layer(player).replaceAnimationWithFade(fade(), modified, true);
        return 1;
    }

    private static int stop() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || layer == null || owner.get() != player) return 0;
        layer.replaceAnimationWithFade(fade(), null);
        return 1;
    }

    private static AbstractFadeModifier fade() {
        return AbstractFadeModifier.standardFadeIn(5, Ease.INOUTSINE);
    }

    /**
     * The player is a new object after respawning or changing the dimension
     */
    private static ModifierLayer<IAnimation> layer(LocalPlayer player) {
        if (layer == null || owner.get() != player) {
            layer = new ModifierLayer<>();
            owner = new WeakReference<>(player);
            PlayerAnimationAccess.getPlayerAnimLayer(player).addAnimLayer(1000, layer);
        }
        return layer;
    }
}
