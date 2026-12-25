package com.therandomlabs.randompatches.util;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.TaggedChoice;
import com.mojang.datafixers.types.templates.TypeTemplate;
import com.mojang.serialization.Dynamic;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.SharedConstants;
import net.minecraft.util.datafix.fixes.References;

/** Changes nothing, and refuses worlds that would have to be converted. */
public final class FakeDataFixer implements DataFixer {
	private final Schema schema = new FakeSchema(SharedConstants.getCurrentVersion().dataVersion().version());

	@Override
	public <T> Dynamic<T> update(DSL.TypeReference type, Dynamic<T> input, int version, int newVersion) {
		if (type == References.LEVEL && version != newVersion) {
			throw new IllegalStateException("Worlds last played on another version of Minecraft cannot be loaded while DataFixerUpper is disabled by RandomPatches.");
		}
		return input;
	}

	@Override
	public Schema getSchema(int key) {
		return schema;
	}

	private static final class FakeSchema extends Schema {
		FakeSchema(int version) {
			super(version, null);
		}

		@Override
		protected Map<String, Type<?>> buildTypes() {
			return Map.of();
		}

		@Override
		public Type<?> getTypeRaw(DSL.TypeReference type) {
			return null;
		}

		@Override
		public Type<?> getType(DSL.TypeReference type) {
			return null;
		}

		@Override
		public Type<?> getChoiceType(DSL.TypeReference type, String choice) {
			return null;
		}

		@Override
		public TaggedChoice.TaggedChoiceType<?> findChoiceType(DSL.TypeReference type) {
			return null;
		}

		@Override
		public void registerTypes(Schema schema, Map<String, Supplier<TypeTemplate>> entities, Map<String, Supplier<TypeTemplate>> blockEntities) {}

		@Override
		public Map<String, Supplier<TypeTemplate>> registerEntities(Schema schema) {
			return Map.of();
		}

		@Override
		public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema schema) {
			return Map.of();
		}
	}
}
