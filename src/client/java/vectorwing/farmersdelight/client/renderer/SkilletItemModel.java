package vectorwing.farmersdelight.client.renderer;

import com.google.common.base.Suppliers;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Transformation;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;
import vectorwing.farmersdelight.common.item.SkilletItem;
import vectorwing.farmersdelight.common.item.component.ItemStackWrapper;
import vectorwing.farmersdelight.common.registry.ModDataComponents;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Item model type {@code farmersdelight:skillet}: port of the NeoForge {@code SkilletItemRenderer} (BEWLR).
 * <p>
 * Draws the skillet's cuboid model (like {@code minecraft:model}) and, outside the GUI, the ingredient stored in
 * {@code SKILLET_INGREDIENT} lying flat on the pan. While {@code SKILLET_FLIP_TIMESTAMP} is set the ingredient is
 * tossed and rotated, and in first person the pan itself tilts, exactly as upstream.
 * <p>
 * Used from {@code assets/farmersdelight/items/skillet.json}:
 * <pre>{"type": "farmersdelight:skillet", "model": "farmersdelight:item/skillet_cooking"}</pre>
 */
public class SkilletItemModel implements ItemModel
{
	private static final float INGREDIENT_MAX_HEIGHT = 0.4F;

	private final ItemQuads quads;
	private final Supplier<Vector3fc[]> extents;
	private final boolean animatedTextures;
	private final ModelRenderProperties properties;
	private final Matrix4fc transformation;

	private SkilletItemModel(QuadCollection quads, ModelRenderProperties properties, Matrix4fc transformation) {
		this.quads = ItemQuads.split(quads.getAll());
		this.extents = Suppliers.memoize(() -> CuboidItemModelWrapper.computeExtents(quads.getAll()));
		this.animatedTextures = quads.hasMaterialFlag(2);
		this.properties = properties;
		this.transformation = transformation;
	}

	@Override
	public void update(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver, ItemDisplayContext displayContext,
					   @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
		output.appendModelIdentityElement(this);

		ItemStack ingredient = item.getOrDefault(ModDataComponents.SKILLET_INGREDIENT.get(), ItemStackWrapper.EMPTY).getStack();
		boolean flipped = item.getOrDefault(ModDataComponents.SKILLET_FLIPPED.get(), false);
		Long flipTimestamp = item.get(ModDataComponents.SKILLET_FLIP_TIMESTAMP.get());

		float animation = 0.0F;
		boolean flipping = false;
		if (!ingredient.isEmpty() && flipTimestamp != null && level != null && displayContext != ItemDisplayContext.GUI) {
			float partialTicks = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
			animation = Math.clamp(((level.getGameTime() - flipTimestamp) + partialTicks) / SkilletItem.FLIP_TIME, 0.0F, 1.0F);
			flipping = true;
			output.setAnimated();
		}

		// --- The pan itself
		ItemStackRenderState.LayerRenderState panLayer = output.newLayer();
		if (item.hasFoil()) {
			panLayer.setFoilType(ItemStackRenderState.FoilType.STANDARD);
			output.setAnimated();
			output.appendModelIdentityElement(ItemStackRenderState.FoilType.STANDARD);
		}
		panLayer.setExtents(this.extents);
		Matrix4f panTransform = new Matrix4f(this.transformation);
		if (animation != 0.0F && displayContext.firstPerson()) {
			panTransform.translate(0.0F, 0.0F, 1.0F);
			panTransform.rotateX(-Mth.sin(animation * Mth.TWO_PI) * 15.0F * Mth.DEG_TO_RAD);
			panTransform.translate(0.0F, 0.0F, -1.0F);
			panTransform.translate(0.0F, 0.0F, -Mth.sin(animation * Mth.PI) * 0.2F);
		}
		panLayer.setLocalTransform(panTransform);
		this.properties.applyToLayer(panLayer, displayContext);
		panLayer.setQuads(this.quads);
		if (this.animatedTextures) {
			output.setAnimated();
		}

		// --- The ingredient lying on the pan (upstream never draws it in GUIs)
		if (ingredient.isEmpty() || displayContext == ItemDisplayContext.GUI) {
			return;
		}

		ItemStackRenderState ingredientState = new ItemStackRenderState();
		resolver.updateForTopItem(ingredientState, ingredient, ItemDisplayContext.FIXED, level, owner, seed);
		if (ingredientState.isEmpty()) {
			return;
		}
		output.appendModelIdentityElement(ingredient.getItem());

		Matrix4f ingredientTransform = new Matrix4f(this.transformation);
		ingredientTransform.translate(0.5F, 1.0F / 16.0F, 0.5F);
		if (flipping) {
			ingredientTransform.translate(0.0F, INGREDIENT_MAX_HEIGHT * Mth.sin(animation * Mth.PI), 0.0F);
			float rotationAnimation = flipped ? animation + 1.0F : animation;
			ingredientTransform.rotateX(180.0F * rotationAnimation * Mth.DEG_TO_RAD);
		} else if (flipped) {
			ingredientTransform.rotateX(Mth.PI);
		}
		ingredientTransform.rotateX(Mth.HALF_PI);
		ingredientTransform.scale(0.5F, 0.5F, 0.5F);

		ItemStackRenderState.LayerRenderState ingredientLayer = output.newLayer();
		ingredientLayer.setLocalTransform(ingredientTransform);
		this.properties.applyToLayer(ingredientLayer, displayContext);
		ingredientLayer.setupSpecialModel(NestedItemRenderer.INSTANCE, ingredientState);
	}

	/**
	 * Submits a nested, already resolved {@link ItemStackRenderState} (the ingredient, resolved in the FIXED context)
	 * at the current pose. The ingredient's own item transform is applied by its layers.
	 */
	private static final class NestedItemRenderer implements SpecialModelRenderer<ItemStackRenderState>
	{
		static final NestedItemRenderer INSTANCE = new NestedItemRenderer();

		@Override
		public void submit(@Nullable ItemStackRenderState argument, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
						   int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor) {
			if (argument != null) {
				argument.submit(poseStack, submitNodeCollector, lightCoords, overlayCoords, outlineColor);
			}
		}

		@Override
		public void getExtents(Consumer<Vector3fc> output) {
		}

		@Override
		public @Nullable ItemStackRenderState extractArgument(ItemStack stack) {
			return null;
		}
	}

	public record Unbaked(Identifier model, Optional<Transformation> transformation) implements ItemModel.Unbaked
	{
		public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
				Identifier.CODEC.fieldOf("model").forGetter(Unbaked::model),
				Transformation.EXTENDED_CODEC.optionalFieldOf("transformation").forGetter(Unbaked::transformation)
		).apply(i, Unbaked::new));

		@Override
		public MapCodec<Unbaked> type() {
			return MAP_CODEC;
		}

		@Override
		public void resolveDependencies(ResolvableModel.Resolver resolver) {
			resolver.markDependency(this.model);
		}

		@Override
		public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
			ModelBaker baker = context.blockModelBaker();
			ResolvedModel resolvedModel = baker.getModel(this.model);
			TextureSlots textureSlots = resolvedModel.getTopTextureSlots();
			QuadCollection quads = resolvedModel.bakeTopGeometry(textureSlots, baker, BlockModelRotation.IDENTITY);
			ModelRenderProperties properties = ModelRenderProperties.fromResolvedModel(baker, resolvedModel, textureSlots);
			return new SkilletItemModel(quads, properties, Transformation.compose(transformation, this.transformation));
		}
	}
}
