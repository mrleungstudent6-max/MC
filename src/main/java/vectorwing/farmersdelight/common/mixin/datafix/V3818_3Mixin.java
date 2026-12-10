package vectorwing.farmersdelight.common.mixin.datafix;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.util.datafix.schemas.V3818_3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.SequencedMap;
import java.util.function.Supplier;

/**
 * Declares Farmer's Delight item-stack-holding data components in the DATA_COMPONENTS schema type, so the stacks inside
 * them are upgraded by later fixes. In 26.4 the component map lives in the static V3818_3#components(Schema), which the
 * later schemas (V4059, V4307, V4996) build on, so one injection covers all of them. Upstream (1.21.1) instead modified
 * the arguments of DSL.optionalFields inside a registerTypes lambda, which no longer exists.
 */
@Mixin(V3818_3.class)
public class V3818_3Mixin
{
	@Inject(method = "components", at = @At("RETURN"))
	private static void farmersdelight$addComponents(Schema schema, CallbackInfoReturnable<SequencedMap<String, Supplier<TypeTemplate>>> cir) {
		var components = cir.getReturnValue();
		components.put("farmersdelight:meal", () -> References.ITEM_STACK.in(schema));
		components.put("farmersdelight:container", () -> References.ITEM_STACK.in(schema));
		// Port addition: introduced after 1.20.5, but also holds an item stack.
		components.put("farmersdelight:skillet_ingredient", () -> References.ITEM_STACK.in(schema));
	}
}
