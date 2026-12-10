package vectorwing.farmersdelight.client.gui;

import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.recipebook.GhostSlots;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.client.mixin.GhostSlotsInvoker;
import vectorwing.farmersdelight.client.recipebook.CookingPotSearchCategory;
import vectorwing.farmersdelight.common.block.entity.container.CookingPotMenu;
import vectorwing.farmersdelight.common.crafting.display.CookingPotRecipeDisplay;
import vectorwing.farmersdelight.common.registry.ModItems;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;
import vectorwing.farmersdelight.common.utility.TextUtils;

import java.util.List;
import java.util.Optional;

/**
 * 26.4 port of upstream CookingPotRecipeBookComponent, modelled on vanilla's FurnaceRecipeBookComponent /
 * CraftingRecipeBookComponent. Tabs: search (all), Meals, Drinks, Misc (see CookingPotRecipeBookTab).
 */
public class CookingPotRecipeBookComponent extends RecipeBookComponent<CookingPotMenu>
{
	protected static final WidgetSprites FILTER_SPRITES = new WidgetSprites(
			Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "recipe_book/cooking_pot_enabled"),
			Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "recipe_book/cooking_pot_disabled"),
			Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "recipe_book/cooking_pot_enabled_highlighted"),
			Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "recipe_book/cooking_pot_disabled_highlighted"));

	private static final Component FILTER_NAME = TextUtils.container("recipe_book.cookable");

	private final boolean enabled;

	public CookingPotRecipeBookComponent(CookingPotMenu menu, boolean enabled) {
		super(menu, createTabs());
		this.enabled = enabled;
	}

	/** Icons as upstream (EnumParameters): compass / vegetable noodles / apple cider / dumplings + tomato sauce. */
	private static List<RecipeBookComponent.TabInfo> createTabs() {
		return List.of(
				new RecipeBookComponent.TabInfo(new ItemStack(Items.COMPASS), Optional.empty(), CookingPotSearchCategory.INSTANCE,
						Component.translatable("gui.recipebook.tab.all")),
				new RecipeBookComponent.TabInfo(ModItems.VEGETABLE_NOODLES.get(), ModRecipeTypes.COOKING_MEALS.get()),
				new RecipeBookComponent.TabInfo(ModItems.APPLE_CIDER.get(), ModRecipeTypes.COOKING_DRINKS.get()),
				new RecipeBookComponent.TabInfo(ModItems.DUMPLINGS.get(), ModItems.TOMATO_SAUCE.get(), ModRecipeTypes.COOKING_MISC.get())
		);
	}

	// -- Config "enableCookingPotRecipeBook" = false: the book never opens (the screen also hides its toggle button).
	// The recipe book open state is stored under RecipeBookType.FURNACE, so it must not be written from here. --

	@Override
	public boolean isVisible() {
		return this.enabled && super.isVisible();
	}

	@Override
	public void setVisible(boolean visible) {
		if (!this.enabled) {
			this.visible = false;
			return;
		}
		super.setVisible(visible);
	}

	@Override
	protected WidgetSprites getFilterButtonTextures() {
		return FILTER_SPRITES;
	}

	@Override
	protected Component getRecipeFilterName() {
		return FILTER_NAME;
	}

	@Override
	protected boolean isCraftingSlot(Slot slot) {
		return slot.index >= 0 && slot.index <= CookingPotMenu.INDEX_CONTAINER;
	}

	@Override
	protected void selectMatchingRecipes(RecipeCollection collection, StackedItemContents stackedContents) {
		collection.selectRecipes(stackedContents, display -> display instanceof CookingPotRecipeDisplay);
	}

	@Override
	protected void fillGhostRecipe(GhostSlots ghostSlots, RecipeDisplay recipe, ContextMap context) {
		GhostSlotsInvoker ghosts = (GhostSlotsInvoker) ghostSlots;
		Slot mealSlot = this.menu.slots.get(CookingPotMenu.INDEX_MEAL);
		if (mealSlot.getItem().isEmpty()) {
			ghosts.farmersdelight$setResult(mealSlot, context, recipe.result());
		}
		if (recipe instanceof CookingPotRecipeDisplay cookingRecipe) {
			Slot containerSlot = this.menu.slots.get(CookingPotMenu.INDEX_CONTAINER);
			if (containerSlot.getItem().isEmpty() && !(cookingRecipe.container() instanceof SlotDisplay.Empty)) {
				ghosts.farmersdelight$setInput(containerSlot, context, cookingRecipe.container());
			}
			// Shapeless 3x2 grid: ingredients go into slots 0-5 in order, matching the server's ServerPlaceRecipe fill order.
			List<Slot> inputSlots = this.menu.getInputGridSlots();
			int count = Math.min(cookingRecipe.ingredients().size(), inputSlots.size());
			for (int i = 0; i < count; i++) {
				ghosts.farmersdelight$setInput(inputSlots.get(i), context, cookingRecipe.ingredients().get(i));
			}
		}
	}
}
