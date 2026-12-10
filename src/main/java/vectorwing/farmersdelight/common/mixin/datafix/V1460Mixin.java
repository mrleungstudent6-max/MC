package vectorwing.farmersdelight.common.mixin.datafix;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.util.datafix.schemas.V1460;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vectorwing.farmersdelight.FarmersDelight;

import java.util.Map;
import java.util.function.Supplier;

/**
 * Registers Farmer's Delight block entities in the DataFixerUpper schema, so item stacks stored inside them
 * (pot/stove/board/skillet inventories, cabinets, baskets) are walked and upgraded when an old world is loaded.
 * Without this, DFU treats these block entities as opaque and nested item stacks keep their old format.
 */
@Mixin(V1460.class)
public abstract class V1460Mixin extends Schema
{
	@Shadow
	protected static void registerInventory(Schema schema, Map<String, Supplier<TypeTemplate>> map, String name) {}

	public V1460Mixin(int versionKey, Schema parent) {
		super(versionKey, parent);
	}

	@Inject(method = "registerBlockEntities", at = @At("RETURN"))
	private void farmersdelight$registerBlockEntities(Schema schema, CallbackInfoReturnable<Map<String, Supplier<TypeTemplate>>> cir) {
		Map<String, Supplier<TypeTemplate>> map = cir.getReturnValue();

		farmersdelight$registerHandlerInventory(schema, map, farmersdelight$id("stove"));
		farmersdelight$registerHandlerInventory(schema, map, farmersdelight$id("cutting_board"));
		// Port addition: the skillet also stores the skillet item itself under "Skillet".
		schema.register(map, farmersdelight$id("skillet"), name ->
				DSL.optionalFields(
						"Inventory", DSL.optionalFields("Items", DSL.list(References.ITEM_STACK.in(schema))),
						"Skillet", References.ITEM_STACK.in(schema)
				));
		schema.register(map, farmersdelight$id("cooking_pot"), name ->
				DSL.optionalFields(
						"Inventory", DSL.optionalFields("Items", DSL.list(References.ITEM_STACK.in(schema))),
						"Container", References.ITEM_STACK.in(schema)
				));

		registerInventory(schema, map, farmersdelight$id("cabinet"));
		registerInventory(schema, map, farmersdelight$id("basket"));
	}

	@Unique
	private static String farmersdelight$id(String path) {
		return FarmersDelight.MODID + ":" + path;
	}

	@Unique
	private static void farmersdelight$registerHandlerInventory(Schema schema, Map<String, Supplier<TypeTemplate>> map, String name) {
		schema.register(map, name, n -> DSL.optionalFields("Inventory", DSL.optionalFields("Items", DSL.list(References.ITEM_STACK.in(schema)))));
	}
}
