package vectorwing.farmersdelight.common.world;

import com.mojang.datafixers.util.Pair;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.*;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.Configuration;
import vectorwing.farmersdelight.common.registry.ModBlocks;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class VillageStructures
{
	/** Call once from the mod initializer. */
	public static void register() {
		ServerLifecycleEvents.SERVER_STARTING.register(VillageStructures::addNewVillageBuilding);
	}

	public static void addNewVillageBuilding(MinecraftServer server) {
		HolderLookup.RegistryLookup<StructureTemplatePool> templatePools = server.registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL);
		HolderLookup.RegistryLookup<StructureProcessorList> processorLists = server.registryAccess().lookupOrThrow(Registries.PROCESSOR_LIST);

		if (Configuration.GENERATE_VILLAGE_COMPOST_HEAPS.get()) {
			addBuildingToPool(templatePools, processorLists, Identifier.parse("minecraft:village/plains/houses"), FarmersDelight.MODID + ":village/houses/plains_compost_pile", 5);
			addBuildingToPool(templatePools, processorLists, Identifier.parse("minecraft:village/snowy/houses"), FarmersDelight.MODID + ":village/houses/snowy_compost_pile", 3);
			addBuildingToPool(templatePools, processorLists, Identifier.parse("minecraft:village/savanna/houses"), FarmersDelight.MODID + ":village/houses/savanna_compost_pile", 4);
			addBuildingToPool(templatePools, processorLists, Identifier.parse("minecraft:village/desert/houses"), FarmersDelight.MODID + ":village/houses/desert_compost_pile", 3);
			addBuildingToPool(templatePools, processorLists, Identifier.parse("minecraft:village/taiga/houses"), FarmersDelight.MODID + ":village/houses/taiga_compost_pile", 4);
		}

		if (Configuration.GENERATE_VILLAGE_FARM_FD_CROPS.get()) {
			StructureProcessor temperateCropProcessor = new RuleProcessor(List.of(
					new ProcessorRule(new RandomBlockMatchTest(Blocks.WHEAT, 0.3F), AlwaysTrueTest.INSTANCE, ModBlocks.CABBAGE_CROP.get().defaultBlockState()),
					new ProcessorRule(new RandomBlockMatchTest(Blocks.WHEAT, 0.3F), AlwaysTrueTest.INSTANCE, ModBlocks.TOMATO_CROP.get().defaultBlockState()),
					new ProcessorRule(new RandomBlockMatchTest(Blocks.WHEAT, 0.3F), AlwaysTrueTest.INSTANCE, ModBlocks.ONION_CROP.get().defaultBlockState())
			));

			StructureProcessor coldCropProcessor = new RuleProcessor(List.of(
					new ProcessorRule(new RandomBlockMatchTest(Blocks.WHEAT, 0.3F), AlwaysTrueTest.INSTANCE, ModBlocks.CABBAGE_CROP.get().defaultBlockState()),
					new ProcessorRule(new RandomBlockMatchTest(Blocks.WHEAT, 0.3F), AlwaysTrueTest.INSTANCE, ModBlocks.ONION_CROP.get().defaultBlockState()),
					new ProcessorRule(new RandomBlockMatchTest(Blocks.POTATOES, 0.2F), AlwaysTrueTest.INSTANCE, ModBlocks.CABBAGE_CROP.get().defaultBlockState()),
					new ProcessorRule(new RandomBlockMatchTest(Blocks.POTATOES, 0.2F), AlwaysTrueTest.INSTANCE, ModBlocks.ONION_CROP.get().defaultBlockState())
			));

			StructureProcessor aridCropProcessor = new RuleProcessor(List.of(
					new ProcessorRule(new RandomBlockMatchTest(Blocks.WHEAT, 0.3F), AlwaysTrueTest.INSTANCE, ModBlocks.CABBAGE_CROP.get().defaultBlockState()),
					new ProcessorRule(new RandomBlockMatchTest(Blocks.WHEAT, 0.3F), AlwaysTrueTest.INSTANCE, ModBlocks.TOMATO_CROP.get().defaultBlockState())
			));

			addNewRuleToProcessorList(Identifier.parse("minecraft:farm_plains"), temperateCropProcessor, processorLists);
			addNewRuleToProcessorList(Identifier.parse("minecraft:farm_savanna"), aridCropProcessor, processorLists);
			addNewRuleToProcessorList(Identifier.parse("minecraft:farm_snowy"), coldCropProcessor, processorLists);
			addNewRuleToProcessorList(Identifier.parse("minecraft:farm_taiga"), temperateCropProcessor, processorLists);
			addNewRuleToProcessorList(Identifier.parse("minecraft:farm_desert"), aridCropProcessor, processorLists);
		}
	}

	// TODO(verify): StructureTemplatePool.rawTemplates/templates and StructureProcessorList.list are private final in 26.4 and
	// no accessor mixin is available to this workstream, so they are written through reflection (field names from mcsrc).
	@SuppressWarnings("unchecked")
	public static void addBuildingToPool(HolderLookup.RegistryLookup<StructureTemplatePool> templatePools,
										 HolderLookup.RegistryLookup<StructureProcessorList> processorLists,
										 Identifier poolId, String nbtPiece, int weight) {
		var poolHolder = templatePools.get(ResourceKey.create(Registries.TEMPLATE_POOL, poolId));
		if (poolHolder.isEmpty()) return;
		StructureTemplatePool pool = poolHolder.get().value();

		Holder<StructureProcessorList> emptyProcessor = processorLists.getOrThrow(
				ResourceKey.create(Registries.PROCESSOR_LIST, Identifier.withDefaultNamespace("empty")));
		SinglePoolElement piece = SinglePoolElement.single(nbtPiece, emptyProcessor).apply(StructureTemplatePool.Projection.RIGID);

		try {
			Field templatesField = StructureTemplatePool.class.getDeclaredField("templates");
			templatesField.setAccessible(true);
			List<StructurePoolElement> templates = (List<StructurePoolElement>) templatesField.get(pool);
			for (int i = 0; i < weight; i++) templates.add(piece);

			Field rawField = StructureTemplatePool.class.getDeclaredField("rawTemplates");
			rawField.setAccessible(true);
			List<Pair<StructurePoolElement, Integer>> raw = new ArrayList<>((List<Pair<StructurePoolElement, Integer>>) rawField.get(pool));
			raw.add(new Pair<>(piece, weight));
			rawField.set(pool, raw);
		} catch (ReflectiveOperationException e) {
			FarmersDelight.LOGGER.warn("Could not add {} to village pool {}", nbtPiece, poolId, e);
		}
	}

	private static void addNewRuleToProcessorList(Identifier targetProcessorList, StructureProcessor processorToAdd,
												  HolderLookup.RegistryLookup<StructureProcessorList> processorLists) {
		processorLists.get(ResourceKey.create(Registries.PROCESSOR_LIST, targetProcessorList)).ifPresent(holder -> {
			StructureProcessorList processorList = holder.value();
			try {
				Field listField = StructureProcessorList.class.getDeclaredField("list");
				listField.setAccessible(true);
				List<StructureProcessor> newList = new ArrayList<>(processorList.list());
				newList.add(processorToAdd);
				listField.set(processorList, newList);
			} catch (ReflectiveOperationException e) {
				FarmersDelight.LOGGER.warn("Could not extend processor list {}", targetProcessorList, e);
			}
		});
	}
}
