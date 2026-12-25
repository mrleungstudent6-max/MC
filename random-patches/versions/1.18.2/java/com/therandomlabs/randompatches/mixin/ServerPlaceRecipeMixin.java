package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.recipebook.ServerPlaceRecipe;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerPlaceRecipe.class)
public abstract class ServerPlaceRecipeMixin {
	/** The recipe only knows the item, so an item with a tag (for example with a "RepairCost") was never found. */
	@Redirect(method = "moveItemToGrid", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;findSlotMatchingUnusedItem(Lnet/minecraft/world/item/ItemStack;)I"))
	private int randompatches$findSlot(Inventory inventory, ItemStack stack) {
		int slot = inventory.findSlotMatchingUnusedItem(stack);
		if (slot != -1 || !RandomPatches.config().miscBugFixes.fixRecipeBookNotMovingIngredientsWithTags) return slot;
		for (int i = 0; i < inventory.items.size(); i++) {
			ItemStack candidate = inventory.items.get(i);
			if (!candidate.isEmpty() && candidate.is(stack.getItem()) && !candidate.isDamaged() && !candidate.isEnchanted() && !candidate.hasCustomHoverName()) return i;
		}
		return -1;
	}
}
