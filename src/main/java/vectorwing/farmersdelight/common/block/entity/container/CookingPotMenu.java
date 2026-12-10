package vectorwing.farmersdelight.common.block.entity.container;


import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;
import vectorwing.farmersdelight.compat.items.ItemStackHandler;
import vectorwing.farmersdelight.compat.items.SlotItemHandler;
import vectorwing.farmersdelight.compat.items.RecipeWrapper;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;
import vectorwing.farmersdelight.common.registry.ModBlocks;
import vectorwing.farmersdelight.common.registry.ModMenuTypes;
import vectorwing.farmersdelight.common.tag.ModTags;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CookingPotMenu extends RecipeBookMenu
{
	/**
	 * 26.4: empty-slot icons are GUI sprites (gui atlas, {@code textures/gui/sprites/...}), no longer block-atlas textures.
	 * The texture must live at {@code assets/farmersdelight/textures/gui/sprites/container/slot/empty_container_slot_bowl.png}.
	 */
	public static final Identifier EMPTY_CONTAINER_SLOT_BOWL = Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "container/slot/empty_container_slot_bowl");

	public static final int INDEX_MEAL = 6;
	public static final int INDEX_CONTAINER = 7;
	public static final int INDEX_OUTPUT = 8;

	public final CookingPotBlockEntity blockEntity;
	public final ItemStackHandler inventory;
	private final ContainerData cookingPotData;
	private final ContainerLevelAccess canInteractWithCallable;
	protected final Level level;

	/**
	 * Client-side constructor, used by the Fabric {@code ExtendedMenuType}: the opening data is the pot's position.
	 */
	public CookingPotMenu(final int windowId, final Inventory playerInventory, final BlockPos pos) {
		this(windowId, playerInventory, getBlockEntity(playerInventory, pos), new SimpleContainerData(4));
	}

	public CookingPotMenu(final int windowId, final Inventory playerInventory, final CookingPotBlockEntity blockEntity, ContainerData cookingPotData) {
		super(ModMenuTypes.COOKING_POT.get(), windowId);
		this.blockEntity = blockEntity;
		this.inventory = blockEntity.getInventory();
		this.cookingPotData = cookingPotData;
		this.level = playerInventory.player.level();
		this.canInteractWithCallable = ContainerLevelAccess.create(Objects.requireNonNull(blockEntity.getLevel()), blockEntity.getBlockPos());

		// Ingredient Slots - 2 Rows x 3 Columns
		int startX = 8;
		int startY = 18;
		int inputStartX = 30;
		int inputStartY = 17;
		int borderSlotSize = 18;
		for (int row = 0; row < 2; ++row) {
			for (int column = 0; column < 3; ++column) {
				this.addSlot(new SlotItemHandler(inventory, (row * 3) + column,
						inputStartX + (column * borderSlotSize),
						inputStartY + (row * borderSlotSize)));
			}
		}

		// Meal Display
		this.addSlot(new CookingPotMealSlot(inventory, 6, 124, 26));

		// Bowl Input
		this.addSlot(new SlotItemHandler(inventory, 7, 92, 55)
		{
			@Override
			public @Nullable Identifier getNoItemIcon() {
				return EMPTY_CONTAINER_SLOT_BOWL;
			}
		});

		// Bowl Output
		this.addSlot(new CookingPotResultSlot(playerInventory.player, blockEntity, inventory, 8, 124, 55));

		// Main Player Inventory
		int startPlayerInvY = startY * 4 + 12;
		for (int row = 0; row < 3; ++row) {
			for (int column = 0; column < 9; ++column) {
				this.addSlot(new Slot(playerInventory, 9 + (row * 9) + column, startX + (column * borderSlotSize),
						startPlayerInvY + (row * borderSlotSize), Slot.Section.INVENTORY));
			}
		}

		// Hotbar
		for (int column = 0; column < 9; ++column) {
			this.addSlot(new Slot(playerInventory, column, startX + (column * borderSlotSize), 142, Slot.Section.HOTBAR));
		}

		this.addDataSlots(cookingPotData);
	}

	private static CookingPotBlockEntity getBlockEntity(final Inventory playerInventory, final BlockPos pos) {
		Objects.requireNonNull(playerInventory, "playerInventory cannot be null");
		Objects.requireNonNull(pos, "pos cannot be null");
		final BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(pos);
		if (blockEntity instanceof CookingPotBlockEntity cookingPot) {
			return cookingPot;
		}
		throw new IllegalStateException("Block entity is not correct! " + blockEntity);
	}

	@Override
	public boolean stillValid(Player playerIn) {
		return stillValid(canInteractWithCallable, playerIn, ModBlocks.COOKING_POT.get());
	}

	@Override
	public ItemStack quickMoveStack(Player playerIn, int index) {
		int indexInventoryStart = INDEX_OUTPUT + 1;
		int indexInventoryEnd = indexInventoryStart + 36;
		ItemStack slotStackCopy = ItemStack.EMPTY;
		Slot slot = this.slots.get(index);
		if (slot.hasItem()) {
			ItemStack slotStack = slot.getItem();
			slotStackCopy = slotStack.copy();
			if (index == INDEX_OUTPUT) {
				if (!this.moveItemStackTo(slotStack, indexInventoryStart, indexInventoryEnd, true)) {
					return ItemStack.EMPTY;
				}
			} else if (index > INDEX_OUTPUT) {
				if (slotStack.is(ModTags.Items.SERVING_CONTAINERS) || slotStack.is(blockEntity.getContainer().getItem())) {
					if (!this.moveItemStackTo(slotStack, INDEX_CONTAINER, INDEX_OUTPUT, false)) {
						return ItemStack.EMPTY;
					}
				} else if (!this.moveItemStackTo(slotStack, 0, INDEX_MEAL, false)) {
					return ItemStack.EMPTY;
				}
			} else if (!this.moveItemStackTo(slotStack, indexInventoryStart, indexInventoryEnd, false)) {
				return ItemStack.EMPTY;
			}

			if (slotStack.isEmpty()) {
				slot.set(ItemStack.EMPTY);
			} else {
				slot.setChanged();
			}

			if (slotStack.getCount() == slotStackCopy.getCount()) {
				return ItemStack.EMPTY;
			}

			slot.onTake(playerIn, slotStack);
		}
		return slotStackCopy;
	}

	public int getCookProgressionScaled() {
		int i = this.cookingPotData.get(0);
		int j = this.cookingPotData.get(1);
		return j != 0 && i != 0 ? i * 24 / j : 0;
	}

	public boolean isHeated() {
		return blockEntity.isHeated();
	}

	// -- Recipe book (26.4: non-generic RecipeBookMenu). Client side: CookingPotScreen / CookingPotRecipeBookComponent. --

	/** Only the six ingredient slots count as "already placed" items; the meal, container and output slots are not recipe inputs. */
	@Override
	public void fillCraftSlotsStackedContents(StackedItemContents helper) {
		for (int i = 0; i < INDEX_MEAL; i++) {
			helper.accountSimpleStack(inventory.getStackInSlot(i));
		}
	}

	/** The 3x2 ingredient grid (menu slots 0-5), in recipe placement order. */
	public List<Slot> getInputGridSlots() {
		return this.slots.subList(0, INDEX_MEAL);
	}

	@Override
	@SuppressWarnings("unchecked")
	public RecipeBookMenu.PostPlaceAction handlePlacement(boolean useMaxItems, boolean allowDroppingItemsToClear, RecipeHolder<?> recipe, ServerLevel serverLevel, Inventory playerInventory) {
		if (!(recipe.value() instanceof CookingPotRecipe)) {
			return RecipeBookMenu.PostPlaceAction.NOTHING;
		}
		RecipeHolder<CookingPotRecipe> typedRecipe = (RecipeHolder<CookingPotRecipe>) recipe;
		List<Slot> inputSlots = new ArrayList<>(this.getInputGridSlots());
		// Vanilla ServerPlaceRecipe: returns grid contents to the inventory, then moves matching items into slots 0-5
		// (shapeless, filled in ingredient order). Exercised by the server self-test (recipe book placement checks).
		return net.minecraft.recipebook.ServerPlaceRecipe.placeRecipe(new net.minecraft.recipebook.ServerPlaceRecipe.CraftingMenuAccess<CookingPotRecipe>()
		{
			@Override
			public void fillCraftSlotsStackedContents(StackedItemContents stackedContents) {
				CookingPotMenu.this.fillCraftSlotsStackedContents(stackedContents);
			}

			@Override
			public void clearCraftingContent() {
				for (int i = 0; i < INDEX_MEAL; i++) {
					CookingPotMenu.this.inventory.setStackInSlot(i, ItemStack.EMPTY);
				}
			}

			@Override
			public boolean recipeMatches(RecipeHolder<CookingPotRecipe> holder) {
				return holder.value().matches(new RecipeWrapper(inventory), serverLevel);
			}
		}, 3, 2, inputSlots, inputSlots, playerInventory, typedRecipe, useMaxItems, allowDroppingItemsToClear);
	}

	/**
	 * 26.4's RecipeBookType is a closed vanilla enum (no enum extension on Fabric), so the furnace type is reused
	 * as a deliberate shortcut (blueprint section 5): open/filter state is shared with the furnace book.
	 */
	@Override
	public RecipeBookType getRecipeBookType() {
		return RecipeBookType.FURNACE;
	}
}
