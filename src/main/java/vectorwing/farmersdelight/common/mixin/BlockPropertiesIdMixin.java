package vectorwing.farmersdelight.common.mixin;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vectorwing.farmersdelight.compat.PendingIds;

@Mixin(BlockBehaviour.Properties.class)
public abstract class BlockPropertiesIdMixin
{
	@Shadow
	private ResourceKey<Block> id;

	@Inject(method = "<init>", at = @At("RETURN"))
	private void farmersdelight$stampId(CallbackInfo ci) {
		if (PendingIds.block != null) {
			this.id = PendingIds.block;
		}
	}
}
