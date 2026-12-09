package vectorwing.farmersdelight.common.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import vectorwing.farmersdelight.common.item.enchantment.BackstabbingEnchantment;
import vectorwing.farmersdelight.common.utility.ItemUtils;

/** Replaces NeoForge's LivingIncomingDamageEvent (backstabbing) and LivingKnockBackEvent (knife knockback). */
@Mixin(LivingEntity.class)
public abstract class LivingEntityCombatMixin
{
	@WrapMethod(method = "hurtServer")
	private boolean farmersdelight$backstab(ServerLevel level, DamageSource source, float damage, Operation<Boolean> original) {
		float modified = BackstabbingEnchantment.modifyIncomingDamage((LivingEntity) (Object) this, source, damage);
		return original.call(level, source, modified);
	}

	@ModifyVariable(method = "knockback(DDDLnet/minecraft/world/damagesource/DamageSource;FZ)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private double farmersdelight$knifeKnockback(double power) {
		LivingEntity self = (LivingEntity) (Object) this;
		LivingEntity attacker = self.getKillCredit();
		ItemStack tool = attacker != null ? attacker.getMainHandItem() : ItemStack.EMPTY;
		if (ItemUtils.isKnife(tool)) {
			return power - 0.1D;
		}
		return power;
	}
}
