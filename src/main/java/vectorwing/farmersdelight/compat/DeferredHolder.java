package vectorwing.farmersdelight.compat;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.function.Supplier;

/** Fabric stand-in for NeoForge's DeferredHolder: registered eagerly, exposes the value and its holder. */
public final class DeferredHolder<R, T extends R> implements Supplier<T>
{
	private final ResourceKey<R> key;
	private final Holder.Reference<T> holder;

	DeferredHolder(ResourceKey<R> key, Holder.Reference<T> holder) {
		this.key = key;
		this.holder = holder;
	}

	@Override
	public T get() {
		return holder.value();
	}

	public T value() {
		return holder.value();
	}

	public Holder<T> holder() {
		return holder;
	}

	public ResourceKey<R> getKey() {
		return key;
	}

	public Identifier getId() {
		return key.identifier();
	}
}
