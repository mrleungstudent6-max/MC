package com.therandomlabs.randompatches.util;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.TaggedChoice;
import com.mojang.datafixers.types.templates.TypeTemplate;
import com.mojang.serialization.Dynamic;
import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;

/** Leaves all data as it is. */
public final class FakeDataFixer implements DataFixer {
	private final Schema schema = new FakeSchema();

	@Override
	public <T> Dynamic<T> update(DSL.TypeReference type, Dynamic<T> input, int version, int newVersion) {
		return input;
	}

	@Override
	public Schema getSchema(int key) {
		return schema;
	}

	private static final class FakeSchema extends Schema {
		FakeSchema() {
			super(1, null);
		}

		@Override
		protected Map<String, Type<?>> buildTypes() {
			return Collections.emptyMap();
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
		public Type<?> getChoiceType(DSL.TypeReference type, String choiceName) {
			return null;
		}

		@Override
		public TaggedChoice.TaggedChoiceType<?> findChoiceType(DSL.TypeReference type) {
			return null;
		}

		@Override
		public void registerTypes(Schema schema, Map<String, Supplier<TypeTemplate>> entityTypes, Map<String, Supplier<TypeTemplate>> blockEntityTypes) {}

		@Override
		public Map<String, Supplier<TypeTemplate>> registerEntities(Schema schema) {
			return Collections.emptyMap();
		}

		@Override
		public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema schema) {
			return Collections.emptyMap();
		}
	}
}
