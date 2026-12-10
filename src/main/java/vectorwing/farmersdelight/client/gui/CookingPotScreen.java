package vectorwing.farmersdelight.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.Configuration;
import vectorwing.farmersdelight.common.block.entity.container.CookingPotMenu;
import vectorwing.farmersdelight.common.utility.TextUtils;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * 26.4: built on vanilla's AbstractRecipeBookScreen (as FurnaceScreen), which provides the green recipe book toggle
 * button, the layout shift when the book is open, ghost-recipe rendering and the recipe book input handling.
 * Slot tooltips are per-{@link SlotWidget} in 26.4: the meal-slot "served on" tooltip is supplied through the slot
 * widgets' {@link SlotWidget.TooltipProvider} (see {@link #updateSlotWidgets()}, same approach as vanilla JukeboxScreen).
 */
public class CookingPotScreen extends AbstractRecipeBookScreen<CookingPotMenu>
{
	private static final Identifier BACKGROUND_TEXTURE = Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "textures/gui/cooking_pot.png");
	private static final int HEAT_X = 47, HEAT_Y = 55, HEAT_W = 17, HEAT_H = 15;
	private static final int ARROW_X = 89, ARROW_Y = 25, ARROW_H = 17;

	private final CookingPotRecipeBookComponent cookingRecipeBook;

	public CookingPotScreen(CookingPotMenu menu, Inventory inventory, Component title) {
		this(menu, new CookingPotRecipeBookComponent(menu, Configuration.ENABLE_COOKING_POT_RECIPE_BOOK.get()), inventory, title);
	}

	private CookingPotScreen(CookingPotMenu menu, CookingPotRecipeBookComponent recipeBook, Inventory inventory, Component title) {
		super(menu, recipeBook, inventory, title);
		this.cookingRecipeBook = recipeBook;
	}

	@Override
	protected void init() {
		super.init();
		this.titleLabelX = 28;
		if (!Configuration.ENABLE_COOKING_POT_RECIPE_BOOK.get()) {
			// The toggle is the only ImageButton on this screen (added by AbstractRecipeBookScreen#init).
			for (GuiEventListener child : List.copyOf(this.children())) {
				if (child instanceof ImageButton) {
					this.removeWidget(child);
				}
			}
		}
	}

	@Override
	protected ScreenPosition getRecipeBookButtonPosition() {
		return new ScreenPosition(this.leftPos + 5, this.height / 2 - 49);
	}

	/**
	 * Same as {@link AbstractRecipeBookScreen#updateSlotWidgets()} (ghost-recipe tooltips on empty slots), but with
	 * upstream's custom tooltip on the filled meal display slot.
	 */
	@Override
	protected void updateSlotWidgets() {
		SlotWidget.TooltipProvider tooltipProvider = new SlotWidget.TooltipProvider()
		{
			@Override
			public Tooltip forFilledSlot(Slot slot, ItemStack contents) {
				return slot.index == CookingPotMenu.INDEX_MEAL ? createMealDisplayTooltip(contents) : Tooltip.createForItem(getTooltipFromItem(minecraft, contents), contents);
			}

			@Override
			public @Nullable Tooltip forEmptySlot(Slot slot) {
				return cookingRecipeBook.getGhostSlotTooltip(slot);
			}
		};
		List<SlotWidget> widgets = new ArrayList<>();
		for (Slot slot : this.menu.slots) {
			widgets.add(new SlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos, tooltipProvider));
		}
		this.setSlotWidgets(widgets);
	}

	/** Upstream renderMealDisplayTooltip: the meal's name (rarity-coloured) plus a gray "Served on: <container>" line. */
	private Tooltip createMealDisplayTooltip(ItemStack mealStack) {
		List<Component> tooltip = new ArrayList<>();
		tooltip.add(mealStack.getItemName().copy().withStyle(mealStack.getRarity().color()));

		ItemStack containerStack = this.menu.blockEntity.getContainer();
		if (!containerStack.isEmpty()) {
			tooltip.add(TextUtils.container("cooking_pot.served_on", containerStack.getItemName().getString()).withStyle(ChatFormatting.GRAY));
		}
		return Tooltip.createForItem(tooltip, mealStack);
	}

	/** The meal display slot is a normal 18x18 slot, not a big crafting result slot. */
	@Override
	protected boolean isBiggerResultSlot() {
		return false;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		graphics.blit(GuiPipeline.TEXTURED, BACKGROUND_TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);

		if (this.menu.isHeated()) {
			graphics.blit(GuiPipeline.TEXTURED, BACKGROUND_TEXTURE, this.leftPos + HEAT_X, this.topPos + HEAT_Y, 176.0F, 0.0F, HEAT_W, HEAT_H, 256, 256);
		}

		int l = this.menu.getCookProgressionScaled();
		graphics.blit(GuiPipeline.TEXTURED, BACKGROUND_TEXTURE, this.leftPos + ARROW_X, this.topPos + ARROW_Y, 176.0F, 15.0F, l + 1, ARROW_H, 256, 256);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		// With a narrow window the open recipe book covers the pot GUI: no heat tooltip then (as upstream's isHovering override).
		if (this.cookingRecipeBook.isVisible() && this.cookingRecipeBook.isWidthTooNarrow()) {
			return;
		}
		double mouseX = this.minecraft.mouseHandler.getScaledXPos(this.minecraft.getWindow());
		double mouseY = this.minecraft.mouseHandler.getScaledYPos(this.minecraft.getWindow());
		if (this.isHovering(HEAT_X, HEAT_Y, HEAT_W, HEAT_H, mouseX, mouseY)) {
			String key = "cooking_pot." + (this.menu.isHeated() ? "heated" : "not_heated");
			graphics.setTooltipForNextFrame(this.font, TextUtils.container(key), (int) mouseX, (int) mouseY);
		}
	}
}
