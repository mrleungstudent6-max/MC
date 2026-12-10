package vectorwing.farmersdelight.common.mixin.datafix;

import com.mojang.serialization.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Optional;
import java.util.function.UnaryOperator;

/**
 * 1.20.4 -> 1.20.5 item componentization: moves a Cooking Pot item's BlockEntityTag.Container and the meal stored in
 * BlockEntityTag.Inventory into the farmersdelight:container / farmersdelight:meal components.
 * <p>
 * Upstream injected at the head of ItemStackComponentizationFix#fixItemStack(ItemStackData, Dynamic), relying on a
 * NeoForge access transformer for the private ItemStackData class. To avoid an access transformer this targets the private
 * class directly and runs at the end of its constructor, which (see ItemStackData#read) is immediately before
 * fixItemStack is called on it, so the effect is identical.
 */
@Mixin(targets = "net.minecraft.util.datafix.fixes.ItemStackComponentizationFix$ItemStackData")
public abstract class ItemStackComponentizationFixMixin
{
	@Shadow
	public abstract boolean is(String id);

	@Shadow
	public abstract void setComponent(String type, Dynamic<?> value);

	@Shadow
	public abstract void fixSubTag(String key, boolean dontFixWhenFieldIsMissing, UnaryOperator<Dynamic<?>> function);

	@Inject(method = "<init>", at = @At("RETURN"))
	private void farmersdelight$fixCookingPot(String item, int count, Dynamic<?> remainder, CallbackInfo ci) {
		if (!is("farmersdelight:cooking_pot")) {
			return;
		}
		fixSubTag("BlockEntityTag", false, subTag -> {
			Optional<? extends Dynamic<?>> container = subTag.get("Container").result();
			container.ifPresent(dynamic -> {
				Dynamic<?> result = dynamic.set("count", dynamic.createInt(dynamic.get("Count").asInt(1))).remove("Count");
				setComponent("farmersdelight:container", result);
			});

			Optional<? extends Dynamic<?>> inventory = subTag.get("Inventory").result();
			if (inventory.isPresent()) {
				List<Dynamic<?>> list = inventory.get().get("Items").asList(dynamic ->
						dynamic.set("count", dynamic.createInt(dynamic.get("Count").asInt(2))).remove("Count").remove("Slot"));
				if (!list.isEmpty()) {
					setComponent("farmersdelight:meal", list.getFirst());
				}
			}

			return subTag.remove("Container").remove("Inventory");
		});
	}
}
