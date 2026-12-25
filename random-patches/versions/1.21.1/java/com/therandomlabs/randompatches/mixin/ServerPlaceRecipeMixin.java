package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.recipebook.ServerPlaceRecipe;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

@Mixin(ServerPlaceRecipe.class)
public abstract class ServerPlaceRecipeMixin {
	@Redirect(method = "moveItemToGrid", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/player/Inventory;findSlotMatchingUnusedItem(Lnet/minecraft/world/item/ItemStack;)I"))
	private int randompatches$ignoreComponents(Inventory inventory, ItemStack wanted) {
		int slot = inventory.findSlotMatchingUnusedItem(wanted);
		if (slot != -1 || !RandomPatches.config().miscBugFixes.fixRecipeBookNotMovingIngredientsWithTags) return slot;
		for (int i = 0; i < inventory.items.size(); i++) {
			ItemStack stack = inventory.items.get(i);
			if (!stack.isEmpty() && ItemStack.isSameItem(stack, wanted) && !stack.isDamaged() && !stack.isEnchanted()
					&& !stack.has(DataComponents.CUSTOM_NAME)) return i;
		}
		return -1;
	}
}
