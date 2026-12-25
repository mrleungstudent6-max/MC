package dev.kosmx.playerAnim.smoke;

import com.mojang.blaze3d.pipeline.RenderTarget;
import dev.kosmx.playerAnim.api.PartKey;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonConfiguration;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.core.util.Vec3f;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

/**
 * Starts a flat world, plays animations, saves screenshots, then stops the game. Only compiled with -Psmoke.
 * Prints "SMOKE OK" or "SMOKE FAILED". Uses reflection where the Minecraft versions are different.
 */
public final class SmokeTest {
    private static final ModifierLayer<IAnimation> LAYER = new ModifierLayer<>();

    public static void start() {
        PlayerAnimationAccess.REGISTER_ANIMATION_EVENT.register((player, stack) -> stack.addAnimLayer(1000, LAYER));
        Thread thread = new Thread(() -> {
            int exit = 1;
            try {
                run();
                System.out.println("SMOKE OK");
                exit = 0;
            } catch (Throwable t) {
                System.out.println("SMOKE FAILED");
                t.printStackTrace(System.out);
            }
            System.out.flush();
            Runtime.getRuntime().halt(exit);
        }, "smoke-test");
        thread.setDaemon(true);
        thread.start();
    }

    private static void run() throws Exception {
        while (mc() == null) Thread.sleep(100); // NeoForge loads the mods before the game
        waitFor("game load", () -> mc().isGameLoadFinished() && screen() != null);
        long animations = PlayerAnimationRegistry.getAnimations().keySet().stream().filter(id -> id.toString().startsWith("pasmoke:")).count();
        System.out.println("SMOKE animations loaded: " + PlayerAnimationRegistry.getAnimations().keySet());
        if (animations != 1) throw new IllegalStateException("The animation resource is not loaded");

        onClient(() -> {
            mc().options.pauseOnLostFocus = false;
            mc().options.tutorialStep = TutorialSteps.NONE;
            mc().options.renderDistance().set(3);
            for (Method m : CreateWorldScreen.class.getMethods()) {
                if (m.getName().equals("testWorld")) {
                    m.invoke(null, mc(), m.getParameterTypes()[1] == Runnable.class ? (Runnable) () -> {} : screen());
                }
            }
        });
        waitFor("create world screen", () -> screen() instanceof CreateWorldScreen);
        onClient(() -> {
            Method create = CreateWorldScreen.class.getDeclaredMethod("onCreate");
            create.setAccessible(true);
            create.invoke(screen());
        });
        onClient(() -> {
            if (screen() instanceof ConfirmScreen) { // Experimental world warning
                Field callback = ConfirmScreen.class.getDeclaredField("callback");
                callback.setAccessible(true);
                ((BooleanConsumer) callback.get(screen())).accept(true);
            }
        });
        waitFor("world load", () -> mc().level != null && mc().player != null && mc().player.tickCount > 60);
        onClient(() -> {
            setScreen(null);
            mc().player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_SWORD));
            mc().player.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            mc().options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        });
        shot("1-no-animation");
        onClient(() -> LAYER.setAnimation(new Pose(FirstPersonMode.NONE, null)));
        shot("2-third-person");
        onClient(() -> {
            mc().player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
            mc().player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
            mc().player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS));
        });
        shot("3-armor");
        onClient(() -> {
            mc().player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.ELYTRA));
            mc().options.setCameraType(CameraType.THIRD_PERSON_BACK);
        });
        shot("4-elytra-back");
        onClient(() -> {
            mc().player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
            mc().options.setCameraType(CameraType.FIRST_PERSON);
        });
        shot("5-first-person-vanilla");
        onClient(() -> LAYER.setAnimation(new Pose(FirstPersonMode.THIRD_PERSON_MODEL, new FirstPersonConfiguration(true, true, true, true))));
        shot("6-first-person-model");
        onClient(() -> {
            mc().player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.LEATHER_CHESTPLATE)); // Covers the whole arm
            LAYER.setAnimation(new Pose(FirstPersonMode.THIRD_PERSON_MODEL, new FirstPersonConfiguration(true, true, true, false).setShowArmor(true)));
        });
        shot("7-first-person-armor-no-left-item");
        onClient(() -> {
            LAYER.setAnimation(null);
            // An empty hand uses the arm that was hidden by the first person pass
            mc().player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        });
        shot("8-first-person-hand");
        onClient(() -> {
            mc().player.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
            mc().options.setCameraType(CameraType.THIRD_PERSON_BACK);
            addCape();
            LAYER.setAnimation(new Pose(FirstPersonMode.NONE, null));
        });
        shot("9-cape");
        onClient(() -> LAYER.setAnimation(new Pose(FirstPersonMode.DISABLED, null))); // Also moves the cape
        shot("a-cape-animated");
        // The animation from the resources, with a real player ticking it
        onClient(() -> {
            mc().options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            LAYER.setAnimation(PlayerAnimationRegistry.getAnimations().entrySet().stream()
                    .filter(e -> e.getKey().toString().startsWith("pasmoke:")).findFirst().orElseThrow().getValue().playAnimation());
        });
        Thread.sleep(400);
        if (!LAYER.isActive()) throw new IllegalStateException("The animation is not playing");
        waitFor("end of the animation", () -> !LAYER.isActive());
        demo();
    }

    /**
     * The built-in animations, through the real client command
     */
    private static void demo() throws Exception {
        var stack = PlayerAnimationAccess.getPlayerAnimLayer(mc().player);
        for (String name : new String[]{"wave", "dance", "flip", "slash", "cheer", "sit", "cast"}) {
            for (String modifier : new String[]{" mirror", " slow", ""}) {
                onClient(() -> mc().player.connection.sendCommand("playeranimator " + name + modifier));
                waitFor("demo " + name + modifier, stack::isActive);
                Thread.sleep(300);
                onClient(() -> mc().player.connection.sendCommand("playeranimator stop"));
                waitFor("demo stop", () -> !stack.isActive());
            }
        }
        onClient(() -> mc().player.connection.sendCommand("playeranimator sit"));
        shot("b-demo-sit");
        onClient(() -> {
            mc().options.setCameraType(CameraType.FIRST_PERSON);
            mc().player.connection.sendCommand("playeranimator cast");
        });
        shot("c-demo-cast");
        // Another animation while one is playing, and one that ends by itself
        onClient(() -> mc().player.connection.sendCommand("playeranimator flip"));
        waitFor("end of the demo", () -> !stack.isActive());
    }

    private static Minecraft mc() {
        return Minecraft.getInstance();
    }

    private static void waitFor(String what, BooleanSupplier condition) throws Exception {
        long end = System.currentTimeMillis() + 90_000;
        while (!CompletableFuture.supplyAsync(condition::getAsBoolean, r -> mc().execute(r)).get(60, TimeUnit.SECONDS)) {
            if (System.currentTimeMillis() > end) throw new IllegalStateException("Timeout: " + what);
            Thread.sleep(100);
        }
        System.out.println("SMOKE done: " + what);
    }

    private interface Action {
        void run() throws Exception;
    }

    private static void onClient(Action action) throws Exception {
        CompletableFuture.runAsync(() -> {
            try {
                action.run();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }, r -> mc().execute(r)).get(60, TimeUnit.SECONDS);
    }

    private static void shot(String name) throws Exception {
        Thread.sleep(2000); // item swap animation, slow software rendering
        CompletableFuture<Void> saved = new CompletableFuture<>();
        File dir = new File(System.getProperty("user.dir"), "smoke");
        onClient(() -> {
            RenderTarget target;
            try {
                target = (RenderTarget) Minecraft.class.getMethod("getMainRenderTarget").invoke(mc());
            } catch (NoSuchMethodException e) {
                target = (RenderTarget) mc().gameRenderer.getClass().getMethod("mainRenderTarget").invoke(mc().gameRenderer);
            }
            new File(dir, "screenshots").mkdirs();
            new File(dir, "screenshots/" + name + ".png").delete();
            for (Method m : Screenshot.class.getMethods()) {
                if (!m.getName().equals("grab") || m.getParameterCount() < 4) continue;
                java.util.function.Consumer<Object> done = message -> saved.complete(null);
                if (m.getParameterCount() == 4) m.invoke(null, dir, name + ".png", target, done);
                else m.invoke(null, dir, name + ".png", target, 1, done);
            }
        });
        saved.get(60, TimeUnit.SECONDS);
        System.out.println("SMOKE screenshot " + name);
    }

    /**
     * The offline player has no cape, use the elytra texture as one
     */
    private static void addCape() throws Exception {
        var info = mc().player.connection.getPlayerInfo(mc().player.getUUID());
        var skin = info.getSkin();
        var components = skin.getClass().getRecordComponents();
        Class<?>[] types = new Class<?>[components.length];
        Object[] values = new Object[components.length];
        for (int i = 0; i < components.length; i++) {
            types[i] = components[i].getType();
            values[i] = components[i].getAccessor().invoke(skin);
            if (components[i].getName().startsWith("cape")) {
                Class<?> id = PlayerAnimationRegistry.KEY.getClass();
                Object texture = id.getMethod("withDefaultNamespace", String.class).invoke(null, "textures/entity/equipment/wings/elytra.png");
                values[i] = types[i] == id ? texture
                        : Class.forName("net.minecraft.core.ClientAsset$ResourceTexture").getConstructor(id, id).newInstance(texture, texture);
            }
        }
        Object newSkin = skin.getClass().getConstructor(types).newInstance(values);
        Field lookup = info.getClass().getDeclaredField("skinLookup");
        lookup.setAccessible(true);
        lookup.set(info, (java.util.function.Supplier<Object>) () -> newSkin);
    }

    private static Screen screen() {
        try {
            try {
                return (Screen) Minecraft.class.getField("screen").get(mc());
            } catch (NoSuchFieldException e) {
                return (Screen) mc().gui.getClass().getMethod("screen").invoke(mc().gui);
            }
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    private static void setScreen(Screen screen) throws Exception {
        try {
            Minecraft.class.getMethod("setScreen", Screen.class).invoke(mc(), screen);
        } catch (NoSuchMethodException e) {
            mc().gui.getClass().getMethod("setScreen", Screen.class).invoke(mc().gui, screen);
        }
    }

    /**
     * A still pose, so the screenshots of the versions can be compared
     */
    private record Pose(FirstPersonMode mode, FirstPersonConfiguration config) implements IAnimation {
        @Override
        public boolean isActive() {
            return true;
        }

        @Override
        public @NotNull Vec3f get3DTransform(@NotNull PartKey part, @NotNull TransformType type, float tickDelta, @NotNull Vec3f value) {
            if (type == TransformType.ROTATION) {
                if (part == PartKey.RIGHT_ARM) return new Vec3f(-1.5f, -0.3f, 0);
                if (part == PartKey.LEFT_ARM) return !mode.isEnabled() ? new Vec3f(0, 0, -1.57f) : new Vec3f(-1.5f, 0.3f, 0);
                if (mode.isEnabled()) return value;
                if (part == PartKey.CAPE && mode == FirstPersonMode.DISABLED) return new Vec3f(0.8f, 0.2f, 0.4f);
                if (part == PartKey.HEAD) return new Vec3f(0, 0, 0.4f);
                if (part == PartKey.TORSO) return new Vec3f(0, 0.5f, 0);
                if (part == PartKey.LEFT_LEG) return new Vec3f(-0.8f, 0, -0.3f);
                if (part == PartKey.BODY) return new Vec3f(0, 0, 0.2f);
            }
            if (type == TransformType.POSITION && part == PartKey.CAPE && mode == FirstPersonMode.DISABLED) return new Vec3f(3, -2, 0);
            if (type == TransformType.SCALE && part == PartKey.RIGHT_ITEM) return new Vec3f(1.5f, 1.5f, 1.5f);
            return value;
        }

        @Override
        public void setupAnim(float tickDelta) {
        }

        @Override
        public @NotNull FirstPersonMode getFirstPersonMode(float tickDelta) {
            return mode;
        }

        @Override
        public @NotNull FirstPersonConfiguration getFirstPersonConfiguration(float tickDelta) {
            return config == null ? new FirstPersonConfiguration() : config;
        }
    }
}
