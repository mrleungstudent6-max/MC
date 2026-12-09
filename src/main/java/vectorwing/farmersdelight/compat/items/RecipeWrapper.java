package vectorwing.farmersdelight.compat.items;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

/** Presents an item handler as a RecipeInput. */
public class RecipeWrapper implements RecipeInput
{
	protected final IItemHandlerModifiable inv;

	public RecipeWrapper(IItemHandlerModifiable inv) {
		this.inv = inv;
	}

	@Override
	public ItemStack getItem(int index) {
		return inv.getStackInSlot(index);
	}

	@Override
	public int size() {
		return inv.getSlots();
	}

	public IItemHandlerModifiable handler() {
		return inv;
	}
}
