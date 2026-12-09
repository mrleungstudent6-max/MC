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
	}

	public static <T> DeferredRegister<T> create(ResourceKey<? extends Registry<T>> registryKey, String modId) {
		return new DeferredRegister<>(registryKey, modId);
	}

	public static DataComponents createDataComponents(ResourceKey<? extends Registry<DataComponentType<?>>> registryKey, String modId) {
		return new DataComponents(registryKey, modId);
	}

	@SuppressWarnings("unchecked")
	public <I extends T> DeferredHolder<T, I> register(String name, Supplier<? extends I> supplier) {
		ResourceKey<T> key = ResourceKey.create(registryKey, Identifier.fromNamespaceAndPath(modId, name));
		boolean isBlock = registryKey.equals(Registries.BLOCK);
		boolean isItem = registryKey.equals(Registries.ITEM);
		if (isBlock) PendingIds.block = (ResourceKey<Block>) (ResourceKey<?>) key;
		if (isItem) PendingIds.item = (ResourceKey<Item>) (ResourceKey<?>) key;
		try {
			I value = supplier.get();
			Holder.Reference<I> holder = Registry.registerForHolder(registry, key, value);
			return new DeferredHolder<>(key, holder);
		} finally {
			if (isBlock) PendingIds.block = null;
			if (isItem) PendingIds.item = null;
		}
	}

	/** For call sites that need a vanilla Holder (e.g. mob effects). */
	@SuppressWarnings("unchecked")
	public <I extends T> Holder<T> registerHolder(String name, Supplier<? extends I> supplier) {
		// The holder is a registry reference of the registry's element type; only the generic view is narrowed.
		return (Holder<T>) (Holder<?>) register(name, supplier).holder();
	}

	public void register() {
		// no-op: kept so ported code that calls register(bus) style hooks still reads naturally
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
