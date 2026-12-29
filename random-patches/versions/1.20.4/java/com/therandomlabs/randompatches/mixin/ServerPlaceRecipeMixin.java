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
	/** Like the recipe book when it counts ingredients, ignores the NBT tag. */
	@Redirect(method = "moveItemToGrid", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/player/Inventory;findSlotMatchingUnusedItem(Lnet/minecraft/world/item/ItemStack;)I"))
	private int randompatches$findIngredient(Inventory inventory, ItemStack wanted) {
		int slot = inventory.findSlotMatchingUnusedItem(wanted);
		if (slot != -1 || !RandomPatches.config().miscBugFixes.fixRecipeBookNotMovingIngredientsWithTags) return slot;
		for (int i = 0; i < inventory.items.size(); i++) {
			ItemStack stack = inventory.items.get(i);
			if (!stack.isEmpty() && stack.is(wanted.getItem()) && !stack.isDamaged() && !stack.isEnchanted() && !stack.hasCustomHoverName()) return i;
		}
		return -1;
	}
}
