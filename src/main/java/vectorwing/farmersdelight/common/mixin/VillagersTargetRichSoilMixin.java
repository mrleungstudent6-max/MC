package vectorwing.farmersdelight.common.mixin;

import com.google.common.collect.ImmutableSet;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.ai.sensing.SecondaryPoiSensor;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FarmlandBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Farmer villagers should also treat modded farmland (Rich Soil Farmland) as a secondary job site. */
@Mixin(SecondaryPoiSensor.class)
public abstract class VillagersTargetRichSoilMixin
{
	@WrapOperation(method = "doTick", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/ImmutableSet;contains(Ljava/lang/Object;)Z"))
	private boolean farmersdelight$detectModdedFarmland(ImmutableSet<Block> instance, Object o, Operation<Boolean> original, @Local(argsOnly = true) Villager villager) {
		if (villager.getVillagerData().profession().is(VillagerProfession.FARMER)) {
			return original.call(instance, o) || o instanceof FarmlandBlock;
		}
		return original.call(instance, o);
	}
}
