package vectorwing.farmersdelight.common.selftest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import vectorwing.farmersdelight.compat.events.ServerLifecycleEvents;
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
		tradeConditionGameplay(server);
		villageGameplay(server);
		mixinGameplay(server, level);
		playerGameplay(server, level);
		transferGameplay(level);
		worldgenGameplay(level);
		featureGameplay(server, level);
		knifeKnockbackGameplay(level);
		nourishmentExhaustionGameplay(level);
		ropeFenceGameplay(level);
		pumpkinPieGameplay(level);
		datafixGameplay(server, level);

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

		neoForgeDataLoading(server);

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
		var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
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
		// NeoForge's FakePlayer has a no-op packet listener, so a separate fake player gets a real vanilla
		// ServerGamePacketListenerImpl (on an unconnected Connection; outgoing packets are only queued).
		var pf = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level,
				new com.mojang.authlib.GameProfile(UUID.fromString("5f0b1c7e-2a41-4b8e-9d1f-fd5e1f7e5701"), "[FD-SelfTest]"));
		var pinv = pf.getInventory();
		try {
			new net.minecraft.server.network.ServerGamePacketListenerImpl(server, new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND),
					pf, net.minecraft.server.network.CommonListenerCookie.createInitial(pf.getGameProfile(), false));
			check(!(pf.connection.getClass().getName().contains("FakePlayer")), "recipebook-packet: could not install a vanilla packet listener");
			pf.setPos(potPos.getX() + 0.5, potPos.getY() + 1, potPos.getZ() + 1.5);
			var pmenu = new vectorwing.farmersdelight.common.block.entity.container.CookingPotMenu(2, pinv, pot, new net.minecraft.world.inventory.SimpleContainerData(4));
			var holder = cooking.get(0);
			List<net.minecraft.world.item.crafting.display.RecipeDisplayEntry> entries = new ArrayList<>();
			recipeManager.listDisplaysForRecipe(holder.id(), entries::add);
			var displayId = entries.get(0).id();
			clearPot(pot);
			pinv.clearContent();
			for (ItemStack st : firstItems(holder.value())) pinv.add(st.copy());
			pf.containerMenu = pmenu;
			check(pmenu.stillValid(pf), "recipebook-packet: fake player cannot use the test pot menu");

			pf.getRecipeBook().remove(holder.id());
			pf.connection.handlePlaceRecipe(new net.minecraft.network.protocol.game.ServerboundPlaceRecipePacket(pmenu.containerId, displayId, false));
			boolean lockedUntouched = pot.getInventory().getStackInSlot(0).isEmpty();
			check(lockedUntouched, "recipebook-packet: a locked (not unlocked) recipe must not be placed");

			pf.getRecipeBook().add(holder.id());
			pf.connection.handlePlaceRecipe(new net.minecraft.network.protocol.game.ServerboundPlaceRecipePacket(pmenu.containerId, displayId, false));
			boolean placed = holder.value().matches(new vectorwing.farmersdelight.compat.items.RecipeWrapper(pot.getInventory()), level);
			check(placed, "recipebook-packet: unlocked recipe was not placed via ServerboundPlaceRecipePacket");
			System.out.println("[FD-TEST] recipe book packet placement (" + holder.id().identifier() + "): locked=" + (lockedUntouched ? "ignored" : "PLACED") + " unlocked=" + (placed ? "placed" : "NOT placed"));
		} catch (Throwable t) {
			t.printStackTrace();
			check(false, "recipebook-packet: exception " + t);
		} finally {
			pf.containerMenu = pf.inventoryMenu;
			pinv.clearContent();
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
		// fd_village_plains_house: 1-3 rolls of one stack each, so about 600 stacks per 300 chests. Far more means the
		// add_table modifiers ignore their loot_table_id condition and all 14 tables are added to every loot roll.
		check(fdItems < 1200, "loot: 300 village plains house chests contained " + fdItems + " FD stacks, expected about 600 (chest modifier conditions ignored?)");
		// A loot table that no chest modifier targets must not get Farmer's Delight chest loot.
		var desert = server.reloadableRegistries().getLootTable(net.minecraft.world.level.storage.loot.BuiltInLootTables.DESERT_PYRAMID);
		int desertFd = 0;
		for (int i = 0; i < 100; i++) {
			var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
					.withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, net.minecraft.world.phys.Vec3.atCenterOf(new BlockPos(0, 100, 0)))
					.create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
			for (var st : desert.getRandomItems(params))
				if (BuiltInRegistries.ITEM.getKey(st.getItem()).getNamespace().equals(FarmersDelight.MODID)) desertFd++;
		}
		check(desertFd == 0, "loot: 100 desert pyramid chests (not targeted) contained " + desertFd + " Farmer's Delight stacks");
		// Block drops must not get chest loot either: a dirt block drops only dirt.
		var dirtDrops = rollBlock(server, level, net.minecraft.world.level.block.Blocks.DIRT, net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState(), ItemStack.EMPTY);
		check(dirtDrops.size() == 1 && dirtDrops.get(0).is(net.minecraft.world.item.Items.DIRT), "loot: dirt block dropped " + dirtDrops + ", expected only dirt");
		System.out.println("[FD-TEST] loot gameplay: cake slices=" + slices + " straw/400=" + straw + " fd chest items/300=" + fdItems + " desert pyramid fd/100=" + desertFd);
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

	private static void mixinGameplay(MinecraftServer server, ServerLevel level) {
		// 1. Dispenser facing a cutting board processes the stored item with the dispensed knife.
		try {
			BlockPos dpos = new BlockPos(0, 130, 60);
			level.setBlock(dpos.below(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
			level.setBlock(dpos.east(), vectorwing.farmersdelight.common.registry.ModBlocks.CUTTING_BOARD.get().defaultBlockState(), 3);
			level.setBlock(dpos, net.minecraft.world.level.block.Blocks.DISPENSER.defaultBlockState()
					.setValue(net.minecraft.world.level.block.DispenserBlock.FACING, net.minecraft.core.Direction.EAST), 3);
			var board = (vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity) level.getBlockEntity(dpos.east());
			var dispenser = (net.minecraft.world.level.block.entity.DispenserBlockEntity) level.getBlockEntity(dpos);
			board.addItem(new net.minecraft.world.item.ItemStack(vectorwing.farmersdelight.common.registry.ModItems.CABBAGE.get()));
			dispenser.setItem(0, new net.minecraft.world.item.ItemStack(vectorwing.farmersdelight.common.registry.ModItems.IRON_KNIFE.get()));
			level.getBlockState(dpos).tick(level, dpos, level.getRandom());
			boolean consumed = board.getStoredItem().isEmpty();
			var drops = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(dpos.east()).inflate(2));
			boolean leaf = drops.stream().anyMatch(e -> e.getItem().is(vectorwing.farmersdelight.common.registry.ModItems.CABBAGE_LEAF.get()));
			check(consumed && leaf, "dispenser: knife dispensed at cutting board: cabbage consumed=" + consumed + " leaf dropped=" + leaf);
			drops.forEach(net.minecraft.world.entity.Entity::discard);
		} catch (Throwable t) { check(false, "dispenser: exception " + t); }

		// 2. Backstabbing enchantment: more damage from behind than from the front.
		try {
			var ench = server.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
					.getOrThrow(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENCHANTMENT, net.minecraft.resources.Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "backstabbing")));
			float[] dmg = new float[2];
			for (int side = 0; side < 2; side++) {
				var knife = new net.minecraft.world.item.ItemStack(vectorwing.farmersdelight.common.registry.ModItems.IRON_KNIFE.get());
				knife.enchant(ench, 3);
				var attacker = net.minecraft.world.entity.EntityTypes.ZOMBIE.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
				var target = net.minecraft.world.entity.EntityTypes.IRON_GOLEM.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
				target.setPos(10, 131, 60);
				target.setYRot(0);
				target.setYHeadRot(0);
				attacker.setPos(10, 131, side == 0 ? 58 : 62); // side 0: behind (north of a south-facing target), side 1: front
				attacker.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, knife);
				float before = target.getHealth();
				target.hurtServer(level, level.damageSources().mobAttack(attacker), 5.0F);
				dmg[side] = before - target.getHealth();
			}
			check(dmg[0] > dmg[1] + 0.5F, "backstab: behind=" + dmg[0] + " front=" + dmg[1] + " (behind should be larger)");
			System.out.println("[FD-TEST] backstab damage: from behind " + dmg[0] + ", from front " + dmg[1]);
		} catch (Throwable t) { check(false, "backstab: exception " + t); }
	}

	private static void playerGameplay(MinecraftServer server, ServerLevel level) {
		try {
			var player = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
			player.setPos(2, 131, 60);
			// Knife on cake -> one slice drops and the cake loses a bite.
			BlockPos cake = new BlockPos(2, 130, 62);
			level.setBlock(cake.below(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
			level.setBlock(cake, net.minecraft.world.level.block.Blocks.CAKE.defaultBlockState(), 3);
			player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(vectorwing.farmersdelight.common.registry.ModItems.IRON_KNIFE.get()));
			var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(cake), net.minecraft.core.Direction.UP, cake, false);
			var result = vectorwing.farmersdelight.common.item.KnifeItem.onCakeInteraction(player, level, net.minecraft.world.InteractionHand.MAIN_HAND, hit);
			int bites = level.getBlockState(cake).getValue(net.minecraft.world.level.block.CakeBlock.BITES);
			boolean slice = !level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(cake).inflate(2)).stream()
					.filter(e -> e.getItem().is(vectorwing.farmersdelight.common.registry.ModItems.CAKE_SLICE.get())).toList().isEmpty();
			check(result.consumesAction() && bites == 1 && slice, "knife on cake: result=" + result + " bites=" + bites + " sliceDropped=" + slice);

			// Nourishment lets the player eat while full; without it a full player cannot.
			player.getFoodData().setFoodLevel(20);
			boolean before = player.canEat(false);
			player.addEffect(new net.minecraft.world.effect.MobEffectInstance(vectorwing.farmersdelight.common.registry.ModEffects.NOURISHMENT, 600));
			boolean after = player.canEat(false);
			check(!before && after, "nourishment: canEat while full before=" + before + " after=" + after + " (expected false then true)");
			player.removeAllEffects();

			// Every Farmer's Delight food can be eaten without errors and keeps its effects.
			int eaten = 0;
			for (var e : BuiltInRegistries.ITEM.entrySet()) {
				if (!e.getKey().identifier().getNamespace().equals(FarmersDelight.MODID)) continue;
				var stack = new net.minecraft.world.item.ItemStack(e.getValue());
				if (stack.get(net.minecraft.core.component.DataComponents.CONSUMABLE) == null) continue;
				try {
					player.getFoodData().setFoodLevel(10);
					stack.finishUsingItem(level, player);
					eaten++;
				} catch (Throwable t) { check(false, "eat " + e.getKey().identifier() + ": " + t); }
			}
			check(eaten >= 30, "eat: only " + eaten + " Farmer's Delight foods consumable");
			System.out.println("[FD-TEST] player gameplay: knife cake bites=" + bites + ", foods eaten=" + eaten);
		} catch (Throwable t) { check(false, "player gameplay: exception " + t); }
	}

	private static long insertVia(net.neoforged.neoforge.transfer.ResourceHandler<net.neoforged.neoforge.transfer.item.ItemResource> st, net.minecraft.world.item.Item item, int count) {
		if (st == null) return -1;
		try (var tx = net.neoforged.neoforge.transfer.transaction.Transaction.openRoot()) {
			long n = st.insert(net.neoforged.neoforge.transfer.item.ItemResource.of(item), count, tx);
			tx.commit();
			return n;
		}
	}

	private static long extractVia(net.neoforged.neoforge.transfer.ResourceHandler<net.neoforged.neoforge.transfer.item.ItemResource> st, net.minecraft.world.item.Item item, int count) {
		if (st == null) return -1;
		try (var tx = net.neoforged.neoforge.transfer.transaction.Transaction.openRoot()) {
			long n = st.extract(net.neoforged.neoforge.transfer.item.ItemResource.of(item), count, tx);
			tx.commit();
			return n;
		}
	}

	/** Hopper/pipe style access through NeoForge's item capability (Capabilities.Item.BLOCK, ResourceHandler + Transaction). */
	private static void transferGameplay(ServerLevel level) {
		try {
			BlockPos pos = new BlockPos(2, 130, 80);
			level.setBlock(pos.below(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
			level.setBlock(pos, vectorwing.farmersdelight.common.registry.ModBlocks.COOKING_POT.get().defaultBlockState(), 3);
			var pot = (vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity) level.getBlockEntity(pos);
			var items = net.neoforged.neoforge.capabilities.Capabilities.Item.BLOCK;
			var top = level.getCapability(items, pos, net.minecraft.core.Direction.UP);
			var side = level.getCapability(items, pos, net.minecraft.core.Direction.NORTH);
			check(top != null && side != null, "transfer: cooking pot exposes no item storage (top=" + top + ", side=" + side + ")");
			long a = insertVia(top, net.minecraft.world.item.Items.CARROT, 5);
			check(a == 5 && pot.getInventory().getStackInSlot(0).is(net.minecraft.world.item.Items.CARROT), "transfer: insert carrots from top inserted " + a);
			long c = insertVia(side, net.minecraft.world.item.Items.BOWL, 3);
			check(c == 3 && pot.getInventory().getStackInSlot(vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity.CONTAINER_SLOT).is(net.minecraft.world.item.Items.BOWL), "transfer: insert bowls from side inserted " + c);
			long b = insertVia(side, net.minecraft.world.item.Items.POTATO, 5);
			check(b == 0, "transfer: inserting a potato from the side should not reach the input slots, inserted " + b);
			pot.getInventory().setStackInSlot(vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity.OUTPUT_SLOT, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BREAD, 2));
			long d = extractVia(side, net.minecraft.world.item.Items.BREAD, 2);
			check(d == 2, "transfer: extract output from side extracted " + d);
			long e = extractVia(side, net.minecraft.world.item.Items.CARROT, 5);
			check(e == 0, "transfer: extracting an input ingredient from the side should be refused, extracted " + e);

			BlockPos bpos = new BlockPos(2, 130, 84);
			level.setBlock(bpos.below(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
			level.setBlock(bpos, vectorwing.farmersdelight.common.registry.ModBlocks.CUTTING_BOARD.get().defaultBlockState(), 3);
			var boardStorage = level.getCapability(items, bpos, net.minecraft.core.Direction.UP);
			long f = insertVia(boardStorage, net.minecraft.world.item.Items.CARROT, 1);
			var board = (vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity) level.getBlockEntity(bpos);
			check(f == 1 && board.getStoredItem().is(net.minecraft.world.item.Items.CARROT), "transfer: cutting board accepted " + f + " item(s)");

			BlockPos cpos = new BlockPos(2, 130, 88);
			level.setBlock(cpos.below(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
			level.setBlock(cpos, vectorwing.farmersdelight.common.registry.ModBlocks.OAK_CABINET.get().defaultBlockState(), 3);
			var cab = level.getCapability(items, cpos, net.minecraft.core.Direction.NORTH);
			long g = insertVia(cab, net.minecraft.world.item.Items.APPLE, 10);
			check(g == 10, "transfer: cabinet accepted " + g + " apples");
			System.out.println("[FD-TEST] transfer: pot top insert " + a + ", side insert refused " + b + ", bowls " + c + ", output extract " + d + ", input extract refused " + e + ", board " + f + ", cabinet " + g);
		} catch (Throwable t) { check(false, "transfer: exception " + t); }
	}

	/** Horizontal knockback taken by a fresh pig hit by {@code attacker} (mob attack or, for players, a real swing). */
	private static double knockbackFrom(ServerLevel level, net.minecraft.world.entity.LivingEntity attacker, ItemStack held, boolean playerSwing) {
		attacker.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, held);
		var target = net.minecraft.world.entity.EntityTypes.PIG.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
		target.setPos(6.5, 141, 100.5);
		target.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
		if (playerSwing && attacker instanceof net.minecraft.world.entity.player.Player p) {
			p.attack(target);
		} else {
			target.hurtServer(level, level.damageSources().mobAttack(attacker), 1.0F);
		}
		var v = target.getDeltaMovement();
		return Math.sqrt(v.x * v.x + v.z * v.z);
	}

	/** LivingEntityCombatMixin#knockback: an attacker holding a knife deals 0.1 less knockback (NeoForge LivingKnockBackEvent upstream). */
	private static void knifeKnockbackGameplay(ServerLevel level) {
		try {
			var zombie = net.minecraft.world.entity.EntityTypes.ZOMBIE.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
			zombie.setPos(4.5, 141, 100.5);
			var knife = new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.IRON_KNIFE.get());
			double bare = knockbackFrom(level, zombie, ItemStack.EMPTY, false);
			double sword = knockbackFrom(level, zombie, new ItemStack(net.minecraft.world.item.Items.IRON_SWORD), false);
			double withKnife = knockbackFrom(level, zombie, knife.copy(), false);
			check(Math.abs(bare - 0.4) < 1e-3, "knife knockback: bare-handed mob hit knockback " + bare + ", expected vanilla 0.4");
			check(Math.abs(sword - 0.4) < 1e-3, "knife knockback: sword mob hit knockback " + sword + ", expected unchanged 0.4");
			check(Math.abs(withKnife - 0.3) < 1e-3, "knife knockback: knife mob hit knockback " + withKnife + ", expected 0.3 (0.4 - 0.1)");

			// Same through a real player swing (kill credit goes through lastHurtByPlayer).
			var player = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
			player.setPos(4.5, 141, 100.5);
			double pBare = knockbackFrom(level, player, ItemStack.EMPTY, true);
			double pKnife = knockbackFrom(level, player, knife.copy(), true);
			check(pKnife > 0 && pKnife < pBare - 0.05, "knife knockback: player swing bare=" + pBare + " knife=" + pKnife + " (knife should be ~0.1 lower)");
			player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
			System.out.println("[FD-TEST] knife knockback: mob bare=" + bare + " sword=" + sword + " knife=" + withKnife + "; player bare=" + pBare + " knife=" + pKnife);
		} catch (Throwable t) { check(false, "knife knockback: exception " + t); }
	}

	/** NourishmentEffect (via FoodDataAccessor) zeroes exhaustion so hunger never drops, unless the player is healing with saturation. */
	private static void nourishmentExhaustionGameplay(ServerLevel level) {
		try {
			var player = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
			var food = player.getFoodData();
			var acc = (vectorwing.farmersdelight.common.mixin.FoodDataAccessor) food;
			player.removeAllEffects();
			player.setHealth(player.getMaxHealth());

			// Baseline: without the effect, 100 ticks of exhaustion drain saturation/food.
			food.setFoodLevel(20);
			food.setSaturation(5.0F);
			for (int t = 0; t < 100; t++) { food.addExhaustion(0.5F); food.tick(player); }
			boolean drained = food.getSaturationLevel() < 5.0F || food.getFoodLevel() < 20;
			check(drained, "nourishment: control run without the effect did not drain food (sat=" + food.getSaturationLevel() + " food=" + food.getFoodLevel() + ")");

			// With the effect ticking every tick, nothing drains.
			food.setFoodLevel(20);
			food.setSaturation(5.0F);
			acc.farmersdelight$setExhaustionLevel(0.0F);
			player.addEffect(new net.minecraft.world.effect.MobEffectInstance(vectorwing.farmersdelight.common.registry.ModEffects.NOURISHMENT, 600));
			var inst = player.getEffect(vectorwing.farmersdelight.common.registry.ModEffects.NOURISHMENT);
			for (int t = 0; t < 100; t++) {
				food.addExhaustion(0.5F);
				inst.tickServer(level, player, () -> {});
				food.tick(player);
			}
			check(food.getSaturationLevel() == 5.0F && food.getFoodLevel() == 20 && acc.farmersdelight$getExhaustionLevel() == 0.0F,
					"nourishment: with effect sat=" + food.getSaturationLevel() + " food=" + food.getFoodLevel() + " exhaustion=" + acc.farmersdelight$getExhaustionLevel() + " (expected 5.0/20/0)");

			// Hurt with saturation available: exhaustion is left alone so saturation can be spent on healing.
			player.setHealth(player.getMaxHealth() - 4.0F);
			acc.farmersdelight$setExhaustionLevel(3.0F);
			inst.tickServer(level, player, () -> {});
			float kept = acc.farmersdelight$getExhaustionLevel();
			check(kept == 3.0F, "nourishment: hurt player with saturation should keep exhaustion 3.0, got " + kept);

			// Hurt but no saturation: exhaustion zeroed again.
			food.setSaturation(0.0F);
			inst.tickServer(level, player, () -> {});
			check(acc.farmersdelight$getExhaustionLevel() == 0.0F, "nourishment: hurt player without saturation should have exhaustion reset, got " + acc.farmersdelight$getExhaustionLevel());
			System.out.println("[FD-TEST] nourishment exhaustion: drained without effect=" + drained + ", kept while healing=" + kept);
			player.removeAllEffects();
			player.setHealth(player.getMaxHealth());
			food.setFoodLevel(20);
			food.setSaturation(5.0F);
		} catch (Throwable t) { check(false, "nourishment exhaustion: exception " + t); }
	}

	/** RopeFenceConnectionMixin: vanilla fences do not connect to rope fences / rope fence gates (both are tagged minecraft:fences / fence_gates). */
	private static void ropeFenceGameplay(ServerLevel level) {
		try {
			BlockState stone = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
			var rope = vectorwing.farmersdelight.common.registry.ModBlocks.ROPE_FENCE.get();
			var ropeGate = vectorwing.farmersdelight.common.registry.ModBlocks.ROPE_FENCE_GATE.get();
			var EAST = net.minecraft.world.level.block.CrossCollisionBlock.EAST;
			var WEST = net.minecraft.world.level.block.CrossCollisionBlock.WEST;
			java.util.Map<String, net.minecraft.world.level.block.Block> fences = new java.util.LinkedHashMap<>();
			fences.put("oak_fence", net.minecraft.world.level.block.Blocks.OAK_FENCE);
			fences.put("nether_brick_fence", net.minecraft.world.level.block.Blocks.NETHER_BRICK_FENCE);
			int z = 104;
			for (var e : fences.entrySet()) {
				// [rope fence][fence][rope fence gate (facing north -> connects east/west)]
				BlockPos mid = new BlockPos(5, 140, z);
				z += 2;
				for (int dx = -2; dx <= 2; dx++) level.setBlock(mid.offset(dx, -1, 0), stone, 3);
				level.setBlock(mid, e.getValue().defaultBlockState(), 3);
				level.setBlock(mid.west(), rope.defaultBlockState(), 3);
				level.setBlock(mid.east(), ropeGate.defaultBlockState(), 3);
				BlockState st = level.getBlockState(mid);
				check(!st.getValue(WEST), "rope fence: " + e.getKey() + " connected to a rope fence: " + st);
				check(!st.getValue(EAST), "rope fence: " + e.getKey() + " connected to a rope fence gate: " + st);
				var fb = (net.minecraft.world.level.block.FenceBlock) e.getValue();
				check(!fb.connectsTo(rope.defaultBlockState(), false, net.minecraft.core.Direction.EAST), "rope fence: " + e.getKey() + "#connectsTo(rope_fence) is true");
				check(!fb.connectsTo(ropeGate.defaultBlockState(), false, net.minecraft.core.Direction.WEST), "rope fence: " + e.getKey() + "#connectsTo(rope_fence_gate) is true");
				// Controls: the mixin must not break normal fence connections.
				check(fb.connectsTo(e.getValue().defaultBlockState(), false, net.minecraft.core.Direction.EAST), "rope fence: " + e.getKey() + " no longer connects to itself");
				check(fb.connectsTo(net.minecraft.world.level.block.Blocks.OAK_FENCE_GATE.defaultBlockState(), false, net.minecraft.core.Direction.WEST), "rope fence: " + e.getKey() + " no longer connects to an oak fence gate");
				// The rope fence itself still joins the rope fence and gate around it.
				BlockState ropeSt = level.getBlockState(mid.west());
				check(!ropeSt.getValue(EAST), "rope fence: rope fence connected to " + e.getKey() + ": " + ropeSt);
			}
			BlockPos r = new BlockPos(5, 140, 110);
			for (int dx = -2; dx <= 2; dx++) level.setBlock(r.offset(dx, -1, 0), stone, 3);
			level.setBlock(r.west(), rope.defaultBlockState(), 3);
			level.setBlock(r, rope.defaultBlockState(), 3);
			level.setBlock(r.east(), ropeGate.defaultBlockState(), 3);
			BlockState rs = level.getBlockState(r);
			check(rs.getValue(WEST) && rs.getValue(EAST), "rope fence: rope fence should connect to rope fence (west) and rope fence gate (east): " + rs);
			System.out.println("[FD-TEST] rope fence: vanilla fences next to rope fence/gate stay unconnected; rope-rope state " + rs);
		} catch (Throwable t) { check(false, "rope fence: exception " + t); }
	}

	/** PlacePumpkinPieMixin: vanilla pumpkin pie places the FD pie block (always by default; only while sneaking when the config says so). */
	private static void pumpkinPieGameplay(ServerLevel level) {
		var cfg = vectorwing.farmersdelight.common.Configuration.ENABLE_PUMPKIN_PIE_SNEAK_TO_PLACE;
		boolean old = cfg.get();
		var player = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
		try {
			var pieBlock = vectorwing.farmersdelight.common.registry.ModBlocks.PUMPKIN_PIE.get();
			BlockState stone = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
			player.setPos(8.5, 141, 112.5);
			String[] cases = {"default/standing", "sneakcfg/standing", "sneakcfg/sneaking"};
			boolean[] cfgVal = {false, true, true};
			boolean[] sneak = {false, false, true};
			boolean[] expectPlaced = {true, false, true};
			StringBuilder log = new StringBuilder();
			for (int k = 0; k < cases.length; k++) {
				BlockPos ground = new BlockPos(8, 140, 114 + k * 2);
				level.setBlock(ground, stone, 3);
				level.setBlock(ground.above(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
				cfg.set(cfgVal[k]);
				player.setShiftKeyDown(sneak[k]);
				var stack = new ItemStack(net.minecraft.world.item.Items.PUMPKIN_PIE, 2);
				player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, stack);
				var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(ground).add(0, 0.5, 0), net.minecraft.core.Direction.UP, ground, false);
				var result = stack.useOn(new net.minecraft.world.item.context.UseOnContext(player, net.minecraft.world.InteractionHand.MAIN_HAND, hit));
				boolean placed = level.getBlockState(ground.above()).is(pieBlock);
				boolean consumed = player.getMainHandItem().getCount() == 1;
				check(placed == expectPlaced[k], "pumpkin pie[" + cases[k] + "]: placed=" + placed + " expected " + expectPlaced[k] + " (result " + result + ")");
				if (expectPlaced[k]) check(consumed && result.consumesAction(), "pumpkin pie[" + cases[k] + "]: placing should consume one pie and an action, count=" + player.getMainHandItem().getCount() + " result=" + result);
				else check(!consumed && !result.consumesAction(), "pumpkin pie[" + cases[k] + "]: not placing must not consume the pie, count=" + player.getMainHandItem().getCount() + " result=" + result);
				log.append(cases[k]).append('=').append(placed).append(' ');
			}
			System.out.println("[FD-TEST] pumpkin pie placement: " + log.toString().trim());
		} catch (Throwable t) { check(false, "pumpkin pie: exception " + t); }
		finally {
			cfg.set(old);
			player.setShiftKeyDown(false);
			player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		}
	}

	private static com.mojang.serialization.Dynamic<net.minecraft.nbt.Tag> fix(MinecraftServer server, com.mojang.datafixers.DSL.TypeReference type, String snbt, int fromVersion) throws Exception {
		var in = new com.mojang.serialization.Dynamic<net.minecraft.nbt.Tag>(net.minecraft.nbt.NbtOps.INSTANCE, net.minecraft.nbt.TagParser.parseCompoundFully(snbt));
		return server.getFixerUpper().update(type, in, fromVersion, net.minecraft.SharedConstants.WORLD_VERSION);
	}

	private static String idAt(com.mojang.serialization.OptionalDynamic<?> d) {
		return d.get("id").asString("<missing>");
	}

	/**
	 * Datafix mixins (V1460Mixin, V3818_3Mixin, ItemStackComponentizationFixMixin) by running vanilla's DataFixer on
	 * old-format data. "minecraft:chain" is renamed to "minecraft:iron_chain" by a vanilla fix (data version 4541), which
	 * only reaches nested item stacks if the schema declares where they are.
	 */
	private static void datafixGameplay(MinecraftServer server, ServerLevel level) {
		var ITEM_STACK = net.minecraft.util.datafix.fixes.References.ITEM_STACK;
		var BLOCK_ENTITY = net.minecraft.util.datafix.fixes.References.BLOCK_ENTITY;
		try {
			// Sanity: the rename really happens for a vanilla container.
			var chest = fix(server, BLOCK_ENTITY, "{id:\"minecraft:chest\",Items:[{Slot:0b,id:\"minecraft:chain\",count:1}]}", 3953);
			String chestId = chest.get("Items").asList(d -> d.get("id").asString("<missing>")).getFirst();
			check(chestId.equals("minecraft:iron_chain"), "datafix: sanity: chest chain was not renamed (" + chestId + "), test assumptions wrong");

			// V1460Mixin: FD block entities expose their nested item stacks (1.21 -> current).
			String[][] bes = {
					{"cabinet", "{id:\"farmersdelight:cabinet\",Items:[{Slot:0b,id:\"minecraft:chain\",count:1}]}", "Items"},
					{"basket", "{id:\"farmersdelight:basket\",Items:[{Slot:0b,id:\"minecraft:chain\",count:1}]}", "Items"},
					{"stove", "{id:\"farmersdelight:stove\",Inventory:{Items:[{Slot:0b,id:\"minecraft:chain\",count:1}]}}", "Inventory"},
					{"cutting_board", "{id:\"farmersdelight:cutting_board\",Inventory:{Items:[{Slot:0b,id:\"minecraft:chain\",count:1}]}}", "Inventory"},
					{"skillet", "{id:\"farmersdelight:skillet\",Inventory:{Items:[{Slot:0b,id:\"minecraft:chain\",count:1}]},Skillet:{id:\"minecraft:chain\",count:1}}", "Inventory"},
					{"cooking_pot", "{id:\"farmersdelight:cooking_pot\",Inventory:{Items:[{Slot:0b,id:\"minecraft:chain\",count:1}]},Container:{id:\"minecraft:chain\",count:1}}", "Inventory"},
			};
			com.mojang.serialization.Dynamic<net.minecraft.nbt.Tag> potFixed = null;
			for (String[] be : bes) {
				var out = fix(server, BLOCK_ENTITY, be[1], 3953);
				var items = be[2].equals("Items") ? out.get("Items") : out.get("Inventory").get("Items");
				String id = items.asList(d -> d.get("id").asString("<missing>")).stream().findFirst().orElse("<none>");
				check(id.equals("minecraft:iron_chain"), "datafix[V1460 " + be[0] + "]: stored item id after fixing is " + id + ", expected minecraft:iron_chain");
				if (be[0].equals("skillet")) check(idAt(out.get("Skillet")).equals("minecraft:iron_chain"), "datafix[V1460 skillet]: Skillet stack id " + idAt(out.get("Skillet")));
				if (be[0].equals("cooking_pot")) {
					check(idAt(out.get("Container")).equals("minecraft:iron_chain"), "datafix[V1460 cooking_pot]: Container stack id " + idAt(out.get("Container")));
					potFixed = out;
				}
			}
			// The fixed cooking pot data loads into a real block entity.
			if (potFixed != null) {
				BlockPos pos = new BlockPos(3, 140, 118);
				level.setBlock(pos.below(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
				level.setBlock(pos, vectorwing.farmersdelight.common.registry.ModBlocks.COOKING_POT.get().defaultBlockState(), 3);
				var pot = (vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity) level.getBlockEntity(pos);
				pot.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), (net.minecraft.nbt.CompoundTag) potFixed.getValue()));
				check(pot.getInventory().getStackInSlot(0).is(net.minecraft.world.item.Items.IRON_CHAIN), "datafix: fixed cooking pot block entity slot 0 = " + pot.getInventory().getStackInSlot(0));
			}

			// V3818_3Mixin: FD item-stack components are walked (1.20.5 -> current).
			var comp = fix(server, ITEM_STACK, "{id:\"farmersdelight:cooking_pot\",count:1,components:{"
					+ "\"farmersdelight:meal\":{id:\"minecraft:chain\",count:2},"
					+ "\"farmersdelight:container\":{id:\"minecraft:chain\",count:1},"
					+ "\"farmersdelight:skillet_ingredient\":{id:\"minecraft:chain\",count:1}}}", 3837);
			for (String c : new String[]{"meal", "container", "skillet_ingredient"}) {
				String id = idAt(comp.get("components").get("farmersdelight:" + c));
				check(id.equals("minecraft:iron_chain"), "datafix[V3818_3 " + c + "]: component stack id after fixing is " + id + ", expected minecraft:iron_chain");
			}

			// ItemStackComponentizationFixMixin: a 1.20.4 cooking pot item with BlockEntityTag becomes meal/container components.
			var old = fix(server, ITEM_STACK, "{id:\"farmersdelight:cooking_pot\",Count:1b,tag:{BlockEntityTag:{"
					+ "Container:{id:\"minecraft:bowl\",Count:1b},"
					+ "Inventory:{Items:[{Slot:6b,id:\"farmersdelight:beef_stew\",Count:2b}]}}}}", 3700);
			var comps = old.get("components");
			String mealId = idAt(comps.get("farmersdelight:meal"));
			int mealCount = comps.get("farmersdelight:meal").get("count").asInt(-1);
			String contId = idAt(comps.get("farmersdelight:container"));
			boolean noBeData = comps.get("minecraft:block_entity_data").result().isEmpty();
			check(mealId.equals("farmersdelight:beef_stew") && mealCount == 2, "datafix[componentization]: meal component = " + mealId + " x" + mealCount + ", expected farmersdelight:beef_stew x2 (" + old.getValue() + ")");
			check(contId.equals("minecraft:bowl"), "datafix[componentization]: container component = " + contId + ", expected minecraft:bowl");
			check(noBeData, "datafix[componentization]: leftover minecraft:block_entity_data " + comps.get("minecraft:block_entity_data").result());
			var stack = ItemStack.CODEC.parse(level.registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), old.getValue());
			var meal = stack.result().map(s -> s.get(vectorwing.farmersdelight.common.registry.ModDataComponents.MEAL.get())).orElse(null);
			check(stack.result().isPresent() && meal != null && meal.getStack().is(vectorwing.farmersdelight.common.registry.ModItems.BEEF_STEW.get()) && meal.getStack().getCount() == 2,
					"datafix[componentization]: fixed stack does not decode to a cooking pot with a beef stew x2 meal: " + stack);
			System.out.println("[FD-TEST] datafix: componentized pot -> " + old.getValue());
		} catch (Throwable t) { t.printStackTrace(); check(false, "datafix: exception " + t); }
	}

	/**
	 * NeoForge-specific data loading: global loot modifiers (data/farmersdelight/loot_modifiers, NeoForge's own
	 * minecraft:loot_modifiers directory) and biome modifiers (data/farmersdelight/neoforge/biome_modifier).
	 */
	private static void neoForgeDataLoading(MinecraftServer server) {
		var man = server.getServerResources().managers().getListener(net.neoforged.neoforge.resource.NeoForgeReloadListeners.LOOT_MODIFIERS_KEY);
		List<String> globalIds = new ArrayList<>();
		for (var mod : man.getSortedModifiers()) {
			var id = man.getId(mod);
			if (id != null && id.getNamespace().equals(FarmersDelight.MODID)) globalIds.add(id.getPath());
		}
		Collections.sort(globalIds);
		System.out.println("[FD-TEST] NeoForge global loot modifiers (farmersdelight): " + globalIds);
		check(globalIds.contains("fd_modifiers"), "neoforge: global loot modifier farmersdelight:fd_modifiers not loaded (got " + globalIds + ")");
		long chestMods = globalIds.stream().filter(p -> p.startsWith("add_loot_")).count();
		check(chestMods == 14, "neoforge: expected 14 add_loot_* chest loot modifiers, got " + chestMods);

		var biomeMods = server.registryAccess().lookup(net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.BIOME_MODIFIERS);
		List<String> bm = biomeMods.map(l -> l.listElements().filter(h -> h.key().identifier().getNamespace().equals(FarmersDelight.MODID))
				.map(h -> h.key().identifier().getPath()).sorted().toList()).orElse(List.of());
		System.out.println("[FD-TEST] NeoForge biome modifiers (farmersdelight): " + bm);
		check(bm.size() == 9, "neoforge: expected 9 Farmer's Delight biome modifiers, got " + bm);
	}

	/** The trade files' "neoforge:conditions" (farmer_trades_enabled / wandering_trader_trades_enabled) follow the config. */
	private static void tradeConditionGameplay(MinecraftServer server) {
		String[][] files = {
				{"farmer/1/onion_emerald", "farmer"},
				{"wandering_trader/emerald_onion", "wandering"}};
		for (String[] f : files) {
			var cfg = f[1].equals("farmer") ? vectorwing.farmersdelight.common.Configuration.ENABLE_FARMERS_BUY_FD_CROPS
					: vectorwing.farmersdelight.common.Configuration.ENABLE_WANDERING_TRADER_SELLS_FD_ITEMS;
			boolean old = cfg.get();
			try {
				var json = JsonParser.parseReader(new InputStreamReader(
						SelfTest.class.getResourceAsStream("/data/farmersdelight/villager_trade/" + f[0] + ".json")));
				var ops = new net.neoforged.neoforge.common.conditions.ConditionalOps<>(
						net.minecraft.resources.RegistryOps.create(com.mojang.serialization.JsonOps.INSTANCE, server.registryAccess()),
						net.neoforged.neoforge.common.conditions.ICondition.IContext.EMPTY);
				var codec = net.neoforged.neoforge.common.conditions.ConditionalOps.createConditionalCodec(net.minecraft.world.item.trading.VillagerTrade.CODEC);
				cfg.set(true);
				var on = codec.parse(ops, json);
				cfg.set(false);
				var off = codec.parse(ops, json);
				check(on.result().map(Optional::isPresent).orElse(false), "trade condition[" + f[0] + "]: config on, trade did not decode: " + on);
				check(off.result().map(Optional::isEmpty).orElse(false), "trade condition[" + f[0] + "]: config off, trade should be skipped: " + off);
				System.out.println("[FD-TEST] trade condition " + f[0] + ": on=" + on.result().map(Optional::isPresent).orElse(null) + " off=" + off.result().map(Optional::isPresent).orElse(null));
			} catch (Throwable t) {
				check(false, "trade condition[" + f[0] + "]: exception " + t);
			} finally {
				cfg.set(old);
			}
		}
	}

}
