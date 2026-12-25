package net.tejty.gamediscs.util;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.tejty.gamediscs.GameDiscsMod;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Collects the objects of one registry. They are created when the loader wants to register them.
 */
public class Registrar<T> {
    public final ResourceKey<? extends Registry<T>> key;
    private final List<Entry<? extends T>> entries = new ArrayList<>();

    public Registrar(ResourceKey<? extends Registry<T>> key) {
        this.key = key;
    }

    public <I extends T> Entry<I> add(String name, Function<Identifier, I> factory) {
        Entry<I> entry = new Entry<>(GameDiscsMod.id(name), factory);
        entries.add(entry);
        return entry;
    }

    public void register(BiConsumer<Identifier, T> registry) {
        for (Entry<? extends T> entry : entries) {
            registry.accept(entry.id, entry.create());
        }
    }

    public static class Entry<T> implements Supplier<T> {
        private final Identifier id;
        private final Function<Identifier, T> factory;
        private T value;

        private Entry(Identifier id, Function<Identifier, T> factory) {
            this.id = id;
            this.factory = factory;
        }

        private T create() {
            return value = factory.apply(id);
        }

        @Override
        public T get() {
            if (value == null) throw new IllegalStateException(id + " is not registered yet");
            return value;
        }
    }
}
