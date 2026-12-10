package vectorwing.farmersdelight.common.selftest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import vectorwing.farmersdelight.FarmersDelight;

import java.io.InputStreamReader;
import java.util.*;

/** Server-side self test. Enabled with -Dfd.selftest=true; halts JVM with code 0 (pass) or 1 (fail). */
public class SelfTest
{
	private static final List<String> failures = new ArrayList<>();
	private static int passed = 0;

	private static void check(boolean ok, String msg) {
		if (ok) passed++; else { failures.add(msg); System.out.println("[FD-TEST] FAIL: " + msg); }
	}

	public static void init() {
		if (!Boolean.getBoolean("fd.selftest")) return;
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			try { run(server); } catch (Throwable t) { t.printStackTrace(); failures.add("exception " + t); }
			System.out.println("[FD-TEST] passed=" + passed + " failed=" + failures.size());
			for (String f : failures) System.out.println("[FD-TEST] FAILED: " + f);
			System.out.println(failures.isEmpty() ? "[FD-TEST] RESULT: PASS" : "[FD-TEST] RESULT: FAIL");
			Runtime.getRuntime().halt(failures.isEmpty() ? 0 : 1);
		});
	}

	private static void run(MinecraftServer server) throws Exception {
		ServerLevel level = server.overworld();
		cookingPotGameplay(server, level);
		cuttingBoardGameplay(server, level);

		JsonObject lang = JsonParser.parseReader(new InputStreamReader(
				SelfTest.class.getResourceAsStream("/assets/farmersdelight/lang/en_us.json"))).getAsJsonObject();
		int items = 0, blocks = 0;
		for (var e : BuiltInRegistries.ITEM.entrySet()) {
			if (!e.getKey().identifier().getNamespace().equals(FarmersDelight.MODID)) continue;
			items++;
			String key = e.getValue().getDescriptionId();
			check(lang.has(key), "item lang key missing: " + key);
		}
		for (var e : BuiltInRegistries.BLOCK.entrySet())
			if (e.getKey().identifier().getNamespace().equals(FarmersDelight.MODID)) blocks++;
		check(items > 150, "item count " + items);
		check(blocks > 100, "block count " + blocks);
		System.out.println("[FD-TEST] items=" + items + " blocks=" + blocks);

		Map<String, Integer> byType = new TreeMap<>();
		for (RecipeHolder<?> r : server.getRecipeManager().getRecipes()) {
			if (!r.id().identifier().getNamespace().equals(FarmersDelight.MODID)) continue;
			byType.merge(BuiltInRegistries.RECIPE_TYPE.getKey(r.value().getType()).toString(), 1, Integer::sum);
		}
		System.out.println("[FD-TEST] recipes " + byType);
		for (String t : new String[]{"farmersdelight:cooking", "farmersdelight:cutting", "minecraft:crafting"})
			check(byType.getOrDefault(t, 0) > 0, "no recipes of type " + t);

		int noLoot = 0;
		for (var e : BuiltInRegistries.BLOCK.entrySet()) {
			if (!e.getKey().identifier().getNamespace().equals(FarmersDelight.MODID)) continue;
			var lt = e.getValue().getLootTable();
			if (lt.isPresent() && server.reloadableRegistries().getLootTable(lt.get()) == net.minecraft.world.level.storage.loot.LootTable.EMPTY) {
				noLoot++;
				System.out.println("[FD-TEST] WARN empty/missing loot table for " + e.getKey().identifier());
			}
		}
		System.out.println("[FD-TEST] blocks with empty/missing loot tables: " + noLoot);

		BlockPos base = new BlockPos(0, 200, 0);
		int i = 0, bes = 0;
		for (var e : BuiltInRegistries.BLOCK.entrySet()) {
			if (!e.getKey().identifier().getNamespace().equals(FarmersDelight.MODID)) continue;
			BlockPos pos = base.offset((i % 32) * 3, 0, (i / 32) * 3);
			i++;
			level.setBlock(pos.below(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
			BlockState st = e.getValue().defaultBlockState();
			try {
				level.setBlock(pos, st, 3);
				BlockEntity be = level.getBlockEntity(pos);
				if (be != null) {
					bes++;
					var out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
					be.saveWithFullMetadata(out);
					var in = TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), out.buildResult());
					be.loadWithComponents(in);
				}
				level.getBlockState(pos).randomTick(level, pos, level.getRandom());
				level.getBlockState(pos).tick(level, pos, level.getRandom());
			} catch (Throwable t) {
				check(false, "exception placing/ticking " + e.getKey().identifier() + ": " + t);
			}
		}
		System.out.println("[FD-TEST] placed " + i + " blocks, " + bes + " block entities round-tripped");
		check(bes >= 10, "block entities placed: " + bes);
	}

	/** For every cooking recipe: build a pot on a lit stove, insert the ingredients, tick, expect the recipe's result. */
	private static void cookingPotGameplay(MinecraftServer server, ServerLevel level) {
		BlockPos base = new BlockPos(0, 150, 0);
		int n = 0, ok = 0;
		for (RecipeHolder<?> holder : server.getRecipeManager().getRecipes()) {
			if (!(holder.value() instanceof vectorwing.farmersdelight.common.crafting.CookingPotRecipe recipe)) continue;
			String name = holder.id().identifier().getPath();
			BlockPos pos = base.offset((n % 16) * 3, 1, (n / 16) * 3);
			n++;
			try {
				level.setBlock(pos.below(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
				level.setBlock(pos.below(), vectorwing.farmersdelight.common.registry.ModBlocks.STOVE.get().defaultBlockState()
						.setValue(vectorwing.farmersdelight.common.block.StoveBlock.LIT, true), 3);
				level.setBlock(pos, vectorwing.farmersdelight.common.registry.ModBlocks.COOKING_POT.get().defaultBlockState(), 3);
				var be = (vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity) level.getBlockEntity(pos);
				if (be == null) { check(false, "cooking[" + name + "]: no block entity"); continue; }
				int slot = 0;
				boolean resolvable = true;
				for (var ing : recipe.getIngredients()) {
					var first = ing.items().findFirst();
					if (first.isEmpty()) { resolvable = false; break; }
					be.getInventory().setStackInSlot(slot++, new net.minecraft.world.item.ItemStack(first.get().value()));
				}
				if (!resolvable) { check(false, "cooking[" + name + "]: an ingredient resolves to no item (tag empty?)"); continue; }
				var container = recipe.getOutputContainer();
				if (!container.isEmpty()) be.getInventory().setStackInSlot(vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity.CONTAINER_SLOT, container.copy());
				check(be.isHeated(), "cooking[" + name + "]: pot is not heated by the lit stove");
				int ticks = recipe.getCookTime() + 20;
				for (int t = 0; t < ticks; t++) {
					vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity.cookingTick(level, pos, level.getBlockState(pos), be);
				}
				var want = recipe.getResultItem().getItem();
				boolean got = be.getInventory().getStackInSlot(vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity.MEAL_DISPLAY_SLOT).is(want)
						|| be.getInventory().getStackInSlot(vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity.OUTPUT_SLOT).is(want);
				check(got, "cooking[" + name + "]: expected " + BuiltInRegistries.ITEM.getKey(want) + " after " + ticks + " ticks");
				if (got) ok++;
			} catch (Throwable t) {
				check(false, "cooking[" + name + "]: exception " + t);
			}
		}
		System.out.println("[FD-TEST] cooking pot gameplay: " + ok + "/" + n + " recipes cooked correctly");
	}

	/** For every cutting recipe: put the input on a board, process with the recipe's tool, expect the guaranteed results as item entities. */
	private static void cuttingBoardGameplay(MinecraftServer server, ServerLevel level) {
		BlockPos base = new BlockPos(0, 170, 0);
		int n = 0, ok = 0;
		for (RecipeHolder<?> holder : server.getRecipeManager().getRecipes()) {
			if (!(holder.value() instanceof vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe recipe)) continue;
			String name = holder.id().identifier().getPath();
			BlockPos pos = base.offset((n % 16) * 3, 1, (n / 16) * 3);
			n++;
			try {
				level.setBlock(pos.below(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
				level.setBlock(pos, vectorwing.farmersdelight.common.registry.ModBlocks.CUTTING_BOARD.get().defaultBlockState(), 3);
				var be = (vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity) level.getBlockEntity(pos);
				var in = recipe.getInput().items().findFirst();
				var tool = recipe.getTool().items().findFirst();
				if (be == null || in.isEmpty() || tool.isEmpty()) { check(false, "cutting[" + name + "]: missing board/input/tool item"); continue; }
				be.addItem(new net.minecraft.world.item.ItemStack(in.get().value()));
				boolean processed = be.processStoredItemUsingTool(new net.minecraft.world.item.ItemStack(tool.get().value()), null);
				boolean consumed = be.getStoredItem().isEmpty();
				var box = new net.minecraft.world.phys.AABB(pos).inflate(2);
				var drops = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, box);
				boolean allGuaranteed = true;
				for (var r : recipe.getRollableResults()) {
					if (r.chance() >= 1.0F && drops.stream().noneMatch(e -> e.getItem().is(r.item().item().value()))) allGuaranteed = false;
				}
				check(processed && consumed && allGuaranteed, "cutting[" + name + "]: processed=" + processed + " consumed=" + consumed + " guaranteedDrops=" + allGuaranteed);
				if (processed && consumed && allGuaranteed) ok++;
				drops.forEach(net.minecraft.world.entity.Entity::discard);
			} catch (Throwable t) {
				check(false, "cutting[" + name + "]: exception " + t);
			}
		}
		System.out.println("[FD-TEST] cutting board gameplay: " + ok + "/" + n + " recipes cut correctly");
	}
}
