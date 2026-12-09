package vectorwing.farmersdelight.common.mixin;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vectorwing.farmersdelight.compat.PendingIds;

@Mixin(Item.Properties.class)
public abstract class ItemPropertiesIdMixin
{
	@Shadow
	private ResourceKey<Item> id;

	@Inject(method = "<init>", at = @At("RETURN"))
	private void farmersdelight$stampId(CallbackInfo ci) {
		if (PendingIds.item != null) {
			this.id = PendingIds.item;
		}
	}
}
