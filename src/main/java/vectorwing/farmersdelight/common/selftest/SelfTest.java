package vectorwing.farmersdelight.common.selftest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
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
		cookingPotRecipeBook(server, level);
		cuttingBoardGameplay(server, level);
		lootGameplay(server, level);
		cropGameplay(level);
		tradeGameplay(server);
		villageGameplay(server);
		worldgenGameplay(level);
		featureGameplay(server, level);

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

	/**
	 * Cooking pot recipe book (server side): recipe display type + categories registered, a display for every cooking
	 * recipe (network round-trip), and recipe placement into the pot's 3x2 grid, both via CookingPotMenu#handlePlacement
	 * and end-to-end through the vanilla ServerboundPlaceRecipePacket handler with a fake player.
	 */
	private static void cookingPotRecipeBook(MinecraftServer server, ServerLevel level) {
		final String MODID = FarmersDelight.MODID;
		check(BuiltInRegistries.RECIPE_DISPLAY.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath(MODID, "cooking_pot"))
				== vectorwing.farmersdelight.common.crafting.display.CookingPotRecipeDisplay.TYPE, "recipebook: recipe display type farmersdelight:cooking_pot not registered");
		var categories = List.of(vectorwing.farmersdelight.common.registry.ModRecipeTypes.COOKING_MEALS.get(),
				vectorwing.farmersdelight.common.registry.ModRecipeTypes.COOKING_DRINKS.get(),
				vectorwing.farmersdelight.common.registry.ModRecipeTypes.COOKING_MISC.get());
		for (String c : new String[]{"cooking_meals", "cooking_drinks", "cooking_misc"}) {
			var cat = BuiltInRegistries.RECIPE_BOOK_CATEGORY.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath(MODID, c));
			check(cat != null && categories.contains(cat), "recipebook: recipe book category " + MODID + ":" + c + " not registered");
		}

		var context = net.minecraft.world.item.crafting.display.SlotDisplayContext.fromLevel(level);
		var recipeManager = server.getRecipeManager();
		Map<String, Integer> perCategory = new TreeMap<>();
		List<RecipeHolder<vectorwing.farmersdelight.common.crafting.CookingPotRecipe>> cooking = new ArrayList<>();
		int displaysOk = 0;
		for (RecipeHolder<?> holder : recipeManager.getRecipes()) {
			if (!(holder.value() instanceof vectorwing.farmersdelight.common.crafting.CookingPotRecipe recipe)) continue;
			@SuppressWarnings("unchecked")
			var typed = (RecipeHolder<vectorwing.farmersdelight.common.crafting.CookingPotRecipe>) holder;
			cooking.add(typed);
			String name = "recipebook[" + holder.id().identifier().getPath() + "]";
			try {
				var displays = recipe.display();
				if (displays.size() != 1 || !(displays.get(0) instanceof vectorwing.farmersdelight.common.crafting.display.CookingPotRecipeDisplay display)) {
					check(false, name + ": expected exactly one CookingPotRecipeDisplay, got " + displays);
					continue;
				}
				boolean ok = display.ingredients().size() == recipe.getIngredients().size()
						&& display.result().resolveForFirstStack(context).is(recipe.getResultItem().getItem())
						&& display.craftingStation().resolveForFirstStack(context).is(vectorwing.farmersdelight.common.registry.ModItems.COOKING_POT.get())
						&& ItemStack.isSameItem(display.container().resolveForFirstStack(context), recipe.getOutputContainer());
				for (int k = 0; ok && k < display.ingredients().size(); k++) {
					var shown = display.ingredients().get(k).resolveForStacks(context);
					var ing = recipe.getIngredients().get(k);
					ok = !shown.isEmpty() && shown.stream().allMatch(ing::test);
				}
				check(ok, name + ": display contents do not match the recipe");
				check(categories.contains(recipe.recipeBookCategory()), name + ": category is not a cooking pot category");
				check(!recipe.placementInfo().isImpossibleToPlace(), name + ": placement info is impossible to place");

				// Network round trip of the display (what the client recipe book receives).
				var buf = new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(), level.registryAccess());
				net.minecraft.world.item.crafting.display.RecipeDisplay.STREAM_CODEC.encode(buf, display);
				var decoded = net.minecraft.world.item.crafting.display.RecipeDisplay.STREAM_CODEC.decode(buf);
				boolean rt = decoded instanceof vectorwing.farmersdelight.common.crafting.display.CookingPotRecipeDisplay d
						&& d.ingredients().size() == display.ingredients().size()
						&& d.cookingTime() == recipe.getCookTime()
						&& ItemStack.matches(d.result().resolveForFirstStack(context), display.result().resolveForFirstStack(context))
						&& ItemStack.matches(d.container().resolveForFirstStack(context), display.container().resolveForFirstStack(context));
				check(rt, name + ": display network round trip mismatch");

				// The recipe manager must index it (this is what ServerRecipeBook sends and what the place-recipe packet refers to).
				List<net.minecraft.world.item.crafting.display.RecipeDisplayEntry> entries = new ArrayList<>();
				recipeManager.listDisplaysForRecipe(holder.id(), entries::add);
				boolean indexed = entries.size() == 1
						&& entries.get(0).category() == recipe.recipeBookCategory()
						&& entries.get(0).craftingRequirements().isPresent()
						&& recipeManager.getRecipeFromDisplay(entries.get(0).id()) != null
						&& recipeManager.getRecipeFromDisplay(entries.get(0).id()).parent() == holder;
				check(indexed, name + ": recipe manager has no (or a wrong) display entry");
				if (ok && rt && indexed) displaysOk++;
				perCategory.merge(BuiltInRegistries.RECIPE_BOOK_CATEGORY.getKey(recipe.recipeBookCategory()).getPath(), 1, Integer::sum);
			} catch (Throwable t) {
				check(false, name + ": exception " + t);
			}
		}
		check(!cooking.isEmpty(), "recipebook: no cooking recipes");
		check(perCategory.getOrDefault("cooking_meals", 0) > 0 && perCategory.getOrDefault("cooking_drinks", 0) > 0,
				"recipebook: expected meals and drinks tabs to be populated, got " + perCategory);
		System.out.println("[FD-TEST] recipe book: " + displaysOk + "/" + cooking.size() + " cooking recipes have a valid display; per tab " + perCategory);

		// -- Placement (clicking a recipe in the book) --
		var fake = net.fabricmc.fabric.api.entity.FakePlayer.get(level);
		var inv = fake.getInventory();
		BlockPos potPos = new BlockPos(0, 120, 64);
		level.setBlock(potPos.below(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
		level.setBlock(potPos, vectorwing.farmersdelight.common.registry.ModBlocks.COOKING_POT.get().defaultBlockState(), 3);
		var pot = (vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity) level.getBlockEntity(potPos);
		if (pot == null) { check(false, "recipebook: no cooking pot block entity for placement tests"); return; }
		fake.setPos(potPos.getX() + 0.5, potPos.getY() + 1, potPos.getZ() + 1.5);
		var menu = new vectorwing.farmersdelight.common.block.entity.container.CookingPotMenu(1, inv, pot, new net.minecraft.world.inventory.SimpleContainerData(4));
		int placedOk = 0;
		for (var holder : cooking) {
			var recipe = holder.value();
			String name = "recipebook-place[" + holder.id().identifier().getPath() + "]";
			try {
				// 1) Only the ingredients (one set) plus junk in the grid: the junk goes back to the inventory, the set is placed.
				clearPot(pot);
				inv.clearContent();
				List<ItemStack> given = firstItems(recipe);
				if (given == null) { check(false, name + ": an ingredient resolves to no item"); continue; }
				for (ItemStack st : given) inv.add(st.copy());
				pot.getInventory().setStackInSlot(0, new ItemStack(net.minecraft.world.item.Items.COBBLESTONE));
				var action = menu.handlePlacement(false, false, holder, level, inv);
				boolean matches = recipe.matches(new vectorwing.farmersdelight.compat.items.RecipeWrapper(pot.getInventory()), level);
				int leftover = 0;
				for (int k = 0; k < inv.getContainerSize(); k++) {
					ItemStack st = inv.getItem(k);
					if (!st.isEmpty() && !st.is(net.minecraft.world.item.Items.COBBLESTONE)) leftover += st.getCount();
				}
				boolean junkBack = countOf(inv, net.minecraft.world.item.Items.COBBLESTONE) == 1;
				boolean step1 = action == net.minecraft.world.inventory.RecipeBookMenu.PostPlaceAction.NOTHING && matches && leftover == 0 && junkBack;
				check(step1, name + ": single placement failed (action=" + action + " matches=" + matches + " leftoverIngredients=" + leftover + " junkReturned=" + junkBack + ")");

				// 2) Missing ingredients: grid is cleared back into the inventory and the client is told to show a ghost recipe.
				inv.clearContent();
				clearPot(pot);
				given.subList(0, given.size() - 1).forEach(st -> inv.add(st.copy()));
				var ghost = menu.handlePlacement(false, false, holder, level, inv);
				boolean gridEmpty = true;
				for (int k = 0; k < vectorwing.farmersdelight.common.block.entity.container.CookingPotMenu.INDEX_MEAL; k++) gridEmpty &= pot.getInventory().getStackInSlot(k).isEmpty();
				boolean step2 = ghost == net.minecraft.world.inventory.RecipeBookMenu.PostPlaceAction.PLACE_GHOST_RECIPE && gridEmpty;
				check(step2, name + ": placement with a missing ingredient should only ghost (action=" + ghost + " gridEmpty=" + gridEmpty + ")");

				// 3) Shift-click (useMaxItems) with 3 sets: every input slot gets min(3, max stack size) items.
				inv.clearContent();
				clearPot(pot);
				int expected = 3;
				for (ItemStack st : given) expected = Math.min(expected, st.getMaxStackSize());
				for (int set = 0; set < 3; set++) for (ItemStack st : given) inv.add(st.copy());
				menu.handlePlacement(true, false, holder, level, inv);
				boolean maxOk = recipe.matches(new vectorwing.farmersdelight.compat.items.RecipeWrapper(pot.getInventory()), level);
				for (int k = 0; k < vectorwing.farmersdelight.common.block.entity.container.CookingPotMenu.INDEX_MEAL; k++) {
					ItemStack st = pot.getInventory().getStackInSlot(k);
					if (!st.isEmpty() && st.getCount() != expected) maxOk = false;
				}
				check(maxOk, name + ": useMaxItems placement should fill each input slot with " + expected);
				if (step1 && step2 && maxOk) placedOk++;
			} catch (Throwable t) {
				check(false, name + ": exception " + t);
			}
		}
		System.out.println("[FD-TEST] recipe book placement: " + placedOk + "/" + cooking.size() + " cooking recipes placed correctly");

		// -- End to end through the vanilla packet handler (what the client sends when a recipe button is clicked) --
		try {
			var holder = cooking.get(0);
			List<net.minecraft.world.item.crafting.display.RecipeDisplayEntry> entries = new ArrayList<>();
			recipeManager.listDisplaysForRecipe(holder.id(), entries::add);
			var displayId = entries.get(0).id();
			clearPot(pot);
			inv.clearContent();
			for (ItemStack st : firstItems(holder.value())) inv.add(st.copy());
			fake.containerMenu = menu;
			check(menu.stillValid(fake), "recipebook-packet: fake player cannot use the test pot menu");

			fake.getRecipeBook().remove(holder.id());
			fake.connection.handlePlaceRecipe(new net.minecraft.network.protocol.game.ServerboundPlaceRecipePacket(menu.containerId, displayId, false));
			boolean lockedUntouched = pot.getInventory().getStackInSlot(0).isEmpty();
			check(lockedUntouched, "recipebook-packet: a locked (not unlocked) recipe must not be placed");

			fake.getRecipeBook().add(holder.id());
			fake.connection.handlePlaceRecipe(new net.minecraft.network.protocol.game.ServerboundPlaceRecipePacket(menu.containerId, displayId, false));
			boolean placed = holder.value().matches(new vectorwing.farmersdelight.compat.items.RecipeWrapper(pot.getInventory()), level);
			check(placed, "recipebook-packet: unlocked recipe was not placed via ServerboundPlaceRecipePacket");
			System.out.println("[FD-TEST] recipe book packet placement (" + holder.id().identifier() + "): locked=" + (lockedUntouched ? "ignored" : "PLACED") + " unlocked=" + (placed ? "placed" : "NOT placed"));
		} catch (Throwable t) {
			check(false, "recipebook-packet: exception " + t);
		} finally {
			fake.containerMenu = fake.inventoryMenu;
			inv.clearContent();
			clearPot(pot);
		}
	}

	private static void clearPot(vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity pot) {
		for (int k = 0; k < pot.getInventory().getSlots(); k++) pot.getInventory().setStackInSlot(k, ItemStack.EMPTY);
	}

	private static int countOf(net.minecraft.world.entity.player.Inventory inv, net.minecraft.world.item.Item item) {
		int c = 0;
		for (int k = 0; k < inv.getContainerSize(); k++) if (inv.getItem(k).is(item)) c += inv.getItem(k).getCount();
		return c;
	}

	/** One stack of the first matching item per ingredient, or null if some ingredient has no items. */
	private static List<ItemStack> firstItems(vectorwing.farmersdelight.common.crafting.CookingPotRecipe recipe) {
		List<ItemStack> out = new ArrayList<>();
		for (var ing : recipe.getIngredients()) {
			var first = ing.items().findFirst();
			if (first.isEmpty()) return null;
			out.add(new ItemStack(first.get().value()));
		}
		return out;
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

	private static java.util.List<net.minecraft.world.item.ItemStack> rollBlock(MinecraftServer server, ServerLevel level, net.minecraft.world.level.block.Block block, BlockState state, net.minecraft.world.item.ItemStack tool) {
		var key = block.getLootTable().orElseThrow();
		var table = server.reloadableRegistries().getLootTable(key);
		var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
				.withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, net.minecraft.world.phys.Vec3.atCenterOf(new BlockPos(0, 100, 0)))
				.withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_STATE, state)
				.withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.TOOL, tool)
				.create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.BLOCK);
		return table.getRandomItems(params);
	}

	private static void lootGameplay(MinecraftServer server, ServerLevel level) {
		int modCount = server.reloadableRegistries().lookup().lookup(vectorwing.farmersdelight.common.loot.modifier.FDLootModifier.REGISTRY_KEY).map(l -> (int) l.listElements().count()).orElse(-1);
		System.out.println("[FD-TEST] FD loot modifiers in registry: " + modCount);
		check(modCount >= 20, "loot: FD loot modifier registry has " + modCount + " entries, expected 23");
		var knife = new net.minecraft.world.item.ItemStack(vectorwing.farmersdelight.common.registry.ModItems.IRON_KNIFE.get());
		// Cutting a cake with a knife must drop 7 cake slices (pastry_slicing modifier).
		var cakeDrops = rollBlock(server, level, net.minecraft.world.level.block.Blocks.CAKE, net.minecraft.world.level.block.Blocks.CAKE.defaultBlockState(), knife);
		int slices = cakeDrops.stream().filter(i -> i.is(vectorwing.farmersdelight.common.registry.ModItems.CAKE_SLICE.get())).mapToInt(net.minecraft.world.item.ItemStack::getCount).sum();
		check(slices == 7, "loot: cake broken with knife dropped " + slices + " cake slices, expected 7");
		var noKnife = rollBlock(server, level, net.minecraft.world.level.block.Blocks.CAKE, net.minecraft.world.level.block.Blocks.CAKE.defaultBlockState(), net.minecraft.world.item.ItemStack.EMPTY);
		check(noKnife.stream().noneMatch(i -> i.is(vectorwing.farmersdelight.common.registry.ModItems.CAKE_SLICE.get())), "loot: cake without knife must not drop slices");
		// Tall grass with a knife drops straw 20% of the time.
		int straw = 0;
		for (int i = 0; i < 400; i++) {
			straw += rollBlock(server, level, net.minecraft.world.level.block.Blocks.TALL_GRASS, net.minecraft.world.level.block.Blocks.TALL_GRASS.defaultBlockState(), knife)
					.stream().filter(s -> s.is(vectorwing.farmersdelight.common.registry.ModItems.STRAW.get())).mapToInt(net.minecraft.world.item.ItemStack::getCount).sum();
		}
		check(straw > 30 && straw < 150, "loot: 400 tall grass breaks with knife gave " + straw + " straw, expected about 80");
		// Chest injection: FD items must show up in vanilla village chests.
		var chest = server.reloadableRegistries().getLootTable(net.minecraft.world.level.storage.loot.BuiltInLootTables.VILLAGE_PLAINS_HOUSE);
		int fdItems = 0;
		for (int i = 0; i < 300; i++) {
			var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
					.withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, net.minecraft.world.phys.Vec3.atCenterOf(new BlockPos(0, 100, 0)))
					.create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
			for (var st : chest.getRandomItems(params))
				if (BuiltInRegistries.ITEM.getKey(st.getItem()).getNamespace().equals(FarmersDelight.MODID)) fdItems++;
		}
		check(fdItems > 0, "loot: 300 village plains house chests contained no Farmer's Delight items");
		System.out.println("[FD-TEST] loot gameplay: cake slices=" + slices + " straw/400=" + straw + " fd chest items/300=" + fdItems);
	}

	private static void cropGameplay(ServerLevel level) {
		java.util.Map<String, net.minecraft.world.level.block.Block> crops = new java.util.LinkedHashMap<>();
		crops.put("cabbages", vectorwing.farmersdelight.common.registry.ModBlocks.CABBAGE_CROP.get());
		crops.put("onions", vectorwing.farmersdelight.common.registry.ModBlocks.ONION_CROP.get());
		crops.put("budding_tomatoes", vectorwing.farmersdelight.common.registry.ModBlocks.BUDDING_TOMATO_CROP.get());
		crops.put("tomatoes", vectorwing.farmersdelight.common.registry.ModBlocks.TOMATO_CROP.get());
		int x = 0;
		for (var e : crops.entrySet()) {
			BlockPos pos = new BlockPos(x, 190, 40);
			x += 3;
			try {
				level.setBlock(pos.below(), net.minecraft.world.level.block.Blocks.FARMLAND.defaultBlockState()
						.setValue(net.minecraft.world.level.block.FarmlandBlock.MOISTURE, 7), 3);
				level.setBlock(pos, e.getValue().defaultBlockState(), 3);
				var ageProp = e.getValue().getStateDefinition().getProperties().stream().filter(p -> p.getName().equals("age")).findFirst();
				if (ageProp.isEmpty()) { check(false, "crop[" + e.getKey() + "]: no age property"); continue; }
				int max = ageProp.get().getPossibleValues().stream().mapToInt(v -> ((Number) v).intValue()).max().orElse(0);
				int ticks = 0;
				for (; ticks < 20000; ticks++) {
					BlockState st = level.getBlockState(pos);
					if (st.getBlock() != e.getValue()) break; // turned into another block (budding -> tomatoes) counts as progress
					if (((Number) st.getValue(ageProp.get())).intValue() >= max) break;
					st.randomTick(level, pos, level.getRandom());
				}
				BlockState end = level.getBlockState(pos);
				boolean grew = end.getBlock() != e.getValue() || ((Number) end.getValue(ageProp.get())).intValue() >= max;
				check(grew, "crop[" + e.getKey() + "]: did not mature in 20000 random ticks (stuck at " + end + ")");
				System.out.println("[FD-TEST] crop " + e.getKey() + " matured after " + ticks + " random ticks -> " + end);
			} catch (Throwable t) {
				check(false, "crop[" + e.getKey() + "]: exception " + t);
			}
		}
	}

	/** Generates real terrain in several areas and counts Farmer's Delight blocks that worldgen placed. */
	private static void worldgenGameplay(ServerLevel level) {
		java.util.Map<String, Integer> found = new java.util.TreeMap<>();
		int[][] centers = {{3000, 3000}, {-3000, 3000}, {3000, -3000}, {-3000, -3000}, {6000, 0}, {0, 6000}, {-6000, 0}, {0, -6000}};
		int chunks = 0;
		long start = System.currentTimeMillis();
		for (int[] c : centers) {
			for (int dx = -5; dx <= 5; dx++) {
				for (int dz = -5; dz <= 5; dz++) {
					var chunk = level.getChunk((c[0] >> 4) + dx, (c[1] >> 4) + dz, net.minecraft.world.level.chunk.status.ChunkStatus.FULL, true);
					chunks++;
					for (int x = 0; x < 16; x++) {
						for (int z = 0; z < 16; z++) {
							int top = chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, x, z);
							for (int y = top - 3; y <= top + 1; y++) {
								var b = chunk.getBlockState(new BlockPos(x, y, z)).getBlock();
								var id = BuiltInRegistries.BLOCK.getKey(b);
								if (id.getNamespace().equals(FarmersDelight.MODID)) found.merge(id.getPath(), 1, Integer::sum);
							}
						}
					}
				}
			}
		}
		System.out.println("[FD-TEST] worldgen: " + chunks + " chunks generated in " + (System.currentTimeMillis() - start) / 1000 + "s; FD blocks found: " + found);
		check(!found.isEmpty(), "worldgen: no Farmer's Delight blocks generated in " + chunks + " chunks");
	}

	/** Places each wild-crop / mushroom placed feature directly on prepared ground and counts the FD blocks it creates. */
	private static void featureGameplay(MinecraftServer server, ServerLevel level) {
		var lookup = server.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.PLACED_FEATURE);
		var gen = level.getChunkSource().getGenerator();
		String[] features = {"patch_wild_cabbages", "patch_wild_onions", "patch_wild_tomatoes", "patch_wild_carrots", "patch_wild_potatoes", "patch_wild_beetroots", "patch_wild_rice", "patch_brown_mushroom_colony", "patch_red_mushroom_colony"};
		for (String name : features) {
			var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.PLACED_FEATURE, vectorwing.farmersdelight.common.utility.RecipeUtils.FDLocation(name));
			var holder = lookup.get(key);
			if (holder.isEmpty()) { check(false, "feature[" + name + "]: placed feature not found in registry"); continue; }
			int placedBlocks = 0;
			try {
				BlockPos origin = new BlockPos(4000, 120, 4000);
				// ground: 48x48 sand/grass slab, 1 block of water over a copy for rice
				boolean sandy = name.contains("cabbage") || name.contains("tomato") || name.contains("rice") || name.contains("beetroot");
				boolean mycelium = name.contains("mushroom");
				for (int dx = -24; dx <= 24; dx++) for (int dz = -24; dz <= 24; dz++) {
					BlockPos g = origin.offset(dx, -1, dz);
					level.setBlock(g, (mycelium ? net.minecraft.world.level.block.Blocks.MYCELIUM : sandy ? net.minecraft.world.level.block.Blocks.SAND : net.minecraft.world.level.block.Blocks.GRASS_BLOCK).defaultBlockState(), 2);
					for (int dy = 0; dy < 4; dy++) level.setBlock(origin.offset(dx, dy, dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
					if (name.contains("rice")) { level.setBlock(g, net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState(), 2); level.setBlock(origin.offset(dx, 0, dz), net.minecraft.world.level.block.Blocks.WATER.defaultBlockState(), 2); }
				}
				var random = level.getRandom();
				for (int attempt = 0; attempt < 30; attempt++) {
					holder.get().value().feature().value().place(level, gen, random, origin.offset(random.nextInt(30) - 15, 0, random.nextInt(30) - 15));
				}
				for (int dx = -24; dx <= 24; dx++) for (int dz = -24; dz <= 24; dz++) for (int dy = -1; dy < 4; dy++) {
					var id = BuiltInRegistries.BLOCK.getKey(level.getBlockState(origin.offset(dx, dy, dz)).getBlock());
					if (id.getNamespace().equals(FarmersDelight.MODID)) placedBlocks++;
				}
			} catch (Throwable t) {
				check(false, "feature[" + name + "]: exception " + t);
				continue;
			}
			check(placedBlocks > 0, "feature[" + name + "]: 30 placement attempts on suitable ground created no blocks");
			System.out.println("[FD-TEST] feature " + name + ": " + placedBlocks + " blocks placed");
		}
	}

	private static void tradeGameplay(MinecraftServer server) {
		var trades = server.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.VILLAGER_TRADE);
		long fd = trades.listElementIds().filter(k -> k.identifier().getNamespace().equals(FarmersDelight.MODID)).count();
		check(fd == 8, "trades: " + fd + " Farmer's Delight villager trades loaded, expected 8 (4 farmer + 4 wandering trader)");
		for (String tag : new String[]{"farmer/level_1", "farmer/level_2", "wandering_trader/common"}) {
			var tagKey = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.VILLAGER_TRADE, net.minecraft.resources.Identifier.withDefaultNamespace(tag));
			boolean has = trades.get(tagKey).map(set -> set.stream().anyMatch(h -> h.unwrapKey().map(k -> k.identifier().getNamespace().equals(FarmersDelight.MODID)).orElse(false))).orElse(false);
			check(has, "trades: tag minecraft:" + tag + " does not contain Farmer's Delight trades");
		}
		System.out.println("[FD-TEST] trades loaded: " + fd);
	}

	private static void villageGameplay(MinecraftServer server) {
		var pools = server.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.TEMPLATE_POOL);
		String[] ids = {"plains", "snowy", "savanna", "desert", "taiga"};
		for (String biome : ids) {
			var pool = pools.get(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.TEMPLATE_POOL, net.minecraft.resources.Identifier.withDefaultNamespace("village/" + biome + "/houses")));
			if (pool.isEmpty()) { check(false, "village: pool village/" + biome + "/houses not found"); continue; }
			var random = net.minecraft.util.RandomSource.create(1);
			long fd = pool.get().value().getShuffledTemplates(random).stream().filter(e -> e.toString().contains(FarmersDelight.MODID)).count();
			check(fd > 0, "village: " + biome + " houses pool contains no Farmer's Delight compost pile");
			System.out.println("[FD-TEST] village " + biome + ": FD compost pile entries in pool = " + fd);
		}
	}
}
