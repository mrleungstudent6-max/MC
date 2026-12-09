package vectorwing.farmersdelight.compat;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.function.Supplier;

/**
 * Fabric stand-in for NeoForge's DeferredHolder. Created at class-init time, bound when its DeferredRegister runs
 * ({@link DeferredRegister#register()}), exactly like NeoForge's registry events.
 */
public final class DeferredHolder<R, T extends R> implements Supplier<T>
{
	private final ResourceKey<R> key;
	private Holder.Reference<T> holder;

	DeferredHolder(ResourceKey<R> key) {
		this.key = key;
	}

	void bind(Holder.Reference<T> holder) {
		this.holder = holder;
	}

	public boolean isBound() {
		return holder != null;
	}

	@Override
	public T get() {
		if (holder == null) {
			throw new IllegalStateException("Registry object not registered yet: " + key);
		}
		return holder.value();
	}

	public T value() {
		return get();
	}

	public Holder<T> holder() {
		if (holder == null) {
			throw new IllegalStateException("Registry object not registered yet: " + key);
		}
		return holder;
	}

	public ResourceKey<R> getKey() {
		return key;
	}

	public Identifier getId() {
		return key.identifier();
	}
}
