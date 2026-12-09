package vectorwing.farmersdelight.common.selftest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import vectorwing.farmersdelight.compat.events.ServerLifecycleEvents;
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

		var fdMods = server.reloadableRegistries().lookup().lookup(vectorwing.farmersdelight.common.loot.modifier.FDLootModifier.REGISTRY_KEY);
		int fdModCount = fdMods.map(l -> (int) l.listElements().count()).orElse(0);
		System.out.println("[FD-TEST] FD loot modifiers loaded: " + fdModCount);
		check(fdModCount >= 20, "FD loot modifiers loaded: " + fdModCount);
		var biomeMods = server.registryAccess().lookup(net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.BIOME_MODIFIERS);
		int bm = biomeMods.map(l -> (int) l.listElements().filter(h -> h.key().identifier().getNamespace().equals(FarmersDelight.MODID)).count()).orElse(0);
		System.out.println("[FD-TEST] FD biome modifiers loaded: " + bm);
		check(bm >= 3, "FD biome modifiers loaded: " + bm);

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
}
