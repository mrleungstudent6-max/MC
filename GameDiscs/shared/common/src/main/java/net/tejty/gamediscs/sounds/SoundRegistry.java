package net.tejty.gamediscs.sounds;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.tejty.gamediscs.util.Registrar;

public class SoundRegistry {
    public static final Registrar<SoundEvent> SOUND_EVENTS = new Registrar<>(Registries.SOUND_EVENT);

    public static final Registrar.Entry<SoundEvent> JUMP = sound("jump");
    public static final Registrar.Entry<SoundEvent> CLICK = sound("click");
    public static final Registrar.Entry<SoundEvent> POINT = sound("point");
    public static final Registrar.Entry<SoundEvent> NEW_BEST = sound("new_best");
    public static final Registrar.Entry<SoundEvent> GAME_OVER = sound("game_over");
    public static final Registrar.Entry<SoundEvent> SELECT = sound("select");
    public static final Registrar.Entry<SoundEvent> CONFIRM = sound("confirm");
    public static final Registrar.Entry<SoundEvent> EXPLOSION = sound("explosion");
    public static final Registrar.Entry<SoundEvent> SHOOT = sound("shoot");
    public static final Registrar.Entry<SoundEvent> SWING = sound("swing");
    public static final Registrar.Entry<SoundEvent> SWITCH = sound("switch");

    private static Registrar.Entry<SoundEvent> sound(String name) {
        return SOUND_EVENTS.add(name, SoundEvent::createVariableRangeEvent);
    }
}
