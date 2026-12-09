package vectorwing.farmersdelight.common.utility;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import vectorwing.farmersdelight.common.tag.CommonTags;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import vectorwing.farmersdelight.compat.items.IItemHandler;
import vectorwing.farmersdelight.common.tag.ModTags;
import vectorwing.farmersdelight.compat.items.ItemStackHandler;

import java.util.Optional;

/**
 * Util for handling ItemStacks and inventories containing them.
 */
public class ItemUtils
{
	/**
	 * Replaces the NeoForge ItemAbility checks: tools are identified through item tags only.
	 */
	public static boolean isKnife(ItemStack stack) {
		return stack.is(ModTags.Items.KNIVES) || stack.is(CommonTags.Items.TOOLS_KNIFE);
	}

	public static void dropItems(Level level, BlockPos pos, IItemHandler inventory) {
		for (int slot = 0; slot < inventory.getSlots(); slot++)
			Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), inventory.getStackInSlot(slot));
	}

	public static void clearItems(ItemStackHandler inventory) {
		for (int i = 0; i < inventory.getSlots(); i++) {
			inventory.setStackInSlot(i, ItemStack.EMPTY);
		}
	}

	public static boolean doesInventoryHaveItems(IItemHandler inventory) {
		for (int i = 0; i < inventory.getSlots(); i++) {
			if (!inventory.getStackInSlot(i).isEmpty()) {
				return true;
			}
		}
		return false;
	}

	public static void spawnItemEntity(Level level, ItemStack stack, double x, double y, double z, double xMotion, double yMotion, double zMotion) {
		ItemEntity entity = new ItemEntity(level, x, y, z, stack);
		entity.setDeltaMovement(xMotion, yMotion, zMotion);
		level.addFreshEntity(entity);
	}

	/**
	 * Checks if the enchantment is registered, and if so, gets that enchantment's level on the passed stack. Defaults to 0 in all edge cases.
	 * @param enchantment The ResourceKey for the enchantment
	 * @param registries The provider for registry lookup
	 * @param stack The stack to be queried
	 * @return The enchantment's level, if the stack is enchanted with it. Returns 0 if not, or if the enchantment is disabled.
	 */
	public static int getValidatedEnchantmentLevel(ResourceKey<Enchantment> enchantment, HolderLookup.Provider registries, ItemStack stack) {
		Optional<Holder.Reference<Enchantment>> fortune = registries.lookup(Registries.ENCHANTMENT).flatMap(lookup -> lookup.get(enchantment));
		return fortune.map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, stack)).orElse(0);
	}
}
