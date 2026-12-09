package vectorwing.farmersdelight.compat;

import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/** Minimal Fabric replacement for NeoForge's DeferredRegister. Entries are registered immediately. */
public class DeferredRegister<T>
{
	private final ResourceKey<? extends Registry<T>> registryKey;
	private final String modId;
	private final Registry<T> registry;

	@SuppressWarnings("unchecked")
	protected DeferredRegister(ResourceKey<? extends Registry<T>> registryKey, String modId) {
		this.registryKey = registryKey;
		this.modId = modId;
		this.registry = (Registry<T>) BuiltInRegistries.REGISTRY.getValue(registryKey.identifier());
		if (this.registry == null) {
			throw new IllegalStateException("Unknown built-in registry " + registryKey);
		}
		ALL.add(this);
	}

	private static final java.util.List<DeferredRegister<?>> ALL = new java.util.concurrent.CopyOnWriteArrayList<>();

	/** Registers every queued DeferredRegister of the given registry. Call from NeoForge's RegisterEvent. */
	public static void registerFor(ResourceKey<? extends Registry<?>> key) {
		for (DeferredRegister<?> r : ALL) {
			if (r.registryKey.equals(key)) r.register();
		}
	}

	public static <T> DeferredRegister<T> create(ResourceKey<? extends Registry<T>> registryKey, String modId) {
		return new DeferredRegister<>(registryKey, modId);
	}

	public static DataComponents createDataComponents(ResourceKey<? extends Registry<DataComponentType<?>>> registryKey, String modId) {
		return new DataComponents(registryKey, modId);
	}

	private record Entry<T>(ResourceKey<T> key, Supplier<? extends T> supplier, DeferredHolder<T, T> holder) {}

	private final java.util.List<Entry<T>> entries = new java.util.ArrayList<>();
	private boolean registered;

	/** Queues an entry; the object is only built when {@link #register()} runs (like NeoForge's registry event). */
	@SuppressWarnings({"unchecked", "rawtypes"})
	public <I extends T> DeferredHolder<T, I> register(String name, Supplier<? extends I> supplier) {
		if (registered) {
			throw new IllegalStateException("Cannot queue " + name + ": " + registryKey + " already registered");
		}
		ResourceKey<T> key = ResourceKey.create(registryKey, Identifier.fromNamespaceAndPath(modId, name));
		DeferredHolder<T, I> holder = new DeferredHolder<>(key);
		entries.add(new Entry(key, supplier, holder));
		return holder;
	}

	/** Registers a value immediately and returns the vanilla Holder (for call sites that need one, e.g. mob effects). */
	@SuppressWarnings("unchecked")
	public <I extends T> Holder<T> registerHolder(String name, Supplier<? extends I> supplier) {
		ResourceKey<T> key = ResourceKey.create(registryKey, Identifier.fromNamespaceAndPath(modId, name));
		return (Holder<T>) Registry.registerForHolder(registry, key, supplier.get());
	}

	/** Builds and registers every queued entry, in queue order. Safe to call once. */
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void register() {
		if (registered) {
			return;
		}
		registered = true;
		boolean isBlock = registryKey.equals(Registries.BLOCK);
		boolean isItem = registryKey.equals(Registries.ITEM);
		for (Entry<T> entry : entries) {
			if (isBlock) PendingIds.block = (ResourceKey<Block>) (ResourceKey<?>) entry.key();
			if (isItem) PendingIds.item = (ResourceKey<Item>) (ResourceKey<?>) entry.key();
			try {
				Holder.Reference ref = Registry.registerForHolder(registry, entry.key(), entry.supplier().get());
				((DeferredHolder) entry.holder()).bind(ref);
			} finally {
				PendingIds.block = null;
				PendingIds.item = null;
			}
		}
		entries.clear();
	}

	public static class DataComponents extends DeferredRegister<DataComponentType<?>>
	{
		protected DataComponents(ResourceKey<? extends Registry<DataComponentType<?>>> registryKey, String modId) {
			super(registryKey, modId);
		}

		@SuppressWarnings({"unchecked", "rawtypes"})
		public <D> DeferredHolder<DataComponentType<?>, DataComponentType<D>> registerComponentType(String name, UnaryOperator<DataComponentType.Builder<D>> builder) {
			return (DeferredHolder) register(name, () -> builder.apply(DataComponentType.builder()).build());
		}
	}
}
