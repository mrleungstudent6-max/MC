package vectorwing.farmersdelight.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.HangingSignRenderer;
import net.minecraft.client.renderer.blockentity.StandingSignRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterRecipeBookSearchCategoriesEvent;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import vectorwing.farmersdelight.client.recipebook.CookingPotSearchCategory;
import vectorwing.farmersdelight.client.renderer.SkilletItemModel;
import net.neoforged.neoforge.client.registries.DeferredClientRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.client.event.KeybindEvents;
import vectorwing.farmersdelight.client.event.TooltipEvents;
import vectorwing.farmersdelight.client.gui.CookingPotScreen;
import vectorwing.farmersdelight.client.gui.CookingPotTooltip;
import vectorwing.farmersdelight.client.gui.HUDOverlays;
import vectorwing.farmersdelight.client.particle.SparkleParticle;
import vectorwing.farmersdelight.client.particle.StarParticle;
import vectorwing.farmersdelight.client.particle.SteamParticle;
import vectorwing.farmersdelight.client.renderer.CuttingBoardRenderer;
import vectorwing.farmersdelight.client.renderer.DefaultStoveRenderer;
import vectorwing.farmersdelight.client.renderer.SkilletRenderer;
import vectorwing.farmersdelight.client_shared.CookingPotTooltipComponent;
import vectorwing.farmersdelight.common.block.entity.container.CookingPotMenu;
import vectorwing.farmersdelight.common.utility.ClientRenderUtils;
import vectorwing.farmersdelight.common.utility.RecipeUtils;

@SuppressWarnings({"unchecked", "rawtypes"})
public class FarmersDelightClient
{
	private static <T> DeferredHolder<T, T> holder(net.minecraft.resources.ResourceKey key, String name) {
		return DeferredHolder.create(key, RecipeUtils.FDLocation(name));
	}

	public static void init(IEventBus modBus) {
		String id = FarmersDelight.MODID;

		var beRenderers = new DeferredClientRegister.BlockEntityRenderers(id);
		beRenderers.registerRenderer((DeferredHolder) holder(Registries.BLOCK_ENTITY_TYPE, "stove"), DefaultStoveRenderer::new);
		beRenderers.registerRenderer((DeferredHolder) holder(Registries.BLOCK_ENTITY_TYPE, "cutting_board"), CuttingBoardRenderer::new);
		beRenderers.registerRenderer((DeferredHolder) holder(Registries.BLOCK_ENTITY_TYPE, "skillet"), SkilletRenderer::new);
		// Canvas signs: the sign body is a block model; vanilla renderers only draw the text.
		beRenderers.registerRenderer((DeferredHolder) holder(Registries.BLOCK_ENTITY_TYPE, "canvas_sign"), StandingSignRenderer::new);
		beRenderers.registerRenderer((DeferredHolder) holder(Registries.BLOCK_ENTITY_TYPE, "hanging_canvas_sign"), HangingSignRenderer::new);
		beRenderers.register(modBus);

		var entityRenderers = new DeferredClientRegister.EntityRenderers(id);
		entityRenderers.registerRenderer((DeferredHolder) holder(Registries.ENTITY_TYPE, "rotten_tomato"), ThrownItemRenderer::new);
		entityRenderers.register(modBus);

		var screens = new DeferredClientRegister.MenuScreen(id);
		screens.registerScreen((DeferredHolder<MenuType<?>, MenuType<CookingPotMenu>>) (DeferredHolder) holder(Registries.MENU, "cooking_pot"), CookingPotScreen::new);
		screens.register(modBus);

		var particles = new DeferredClientRegister.ParticleProviders(id);
		particles.registerSpriteRegistration((DeferredHolder<ParticleType<?>, ParticleType<SimpleParticleType>>) (DeferredHolder) holder(Registries.PARTICLE_TYPE, "steam"), () -> SteamParticle.Factory::new);
		particles.registerSpriteRegistration((DeferredHolder<ParticleType<?>, ParticleType<SimpleParticleType>>) (DeferredHolder) holder(Registries.PARTICLE_TYPE, "star"), () -> StarParticle.Factory::new);
		particles.registerSpriteRegistration((DeferredHolder<ParticleType<?>, ParticleType<SimpleParticleType>>) (DeferredHolder) holder(Registries.PARTICLE_TYPE, "sparkle"), () -> SparkleParticle.Factory::new);
		particles.register(modBus);

		modBus.addListener(RegisterClientTooltipComponentFactoriesEvent.class, event ->
				event.register(CookingPotTooltipComponent.class, CookingPotTooltip::new));
		modBus.addListener(HUDOverlays::registerLayers);

		// Skillet item model type ("farmersdelight:skillet" in items/skillet.json): ingredient on the pan + flip animation.
		var itemModels = net.neoforged.neoforge.registries.DeferredRegister.create(net.minecraft.client.core.registries.ClientRegistries.ITEM_MODEL_TYPE, id);
		itemModels.register("skillet", () -> SkilletItemModel.Unbaked.MAP_CODEC);
		itemModels.register(modBus);

		// Cooking pot recipe book: "all" tab aggregating the three cooking categories.
		modBus.addListener(RegisterRecipeBookSearchCategoriesEvent.class, event ->
				event.register(CookingPotSearchCategory.INSTANCE, CookingPotSearchCategory.INSTANCE.includedCategories().toArray(new RecipeBookCategory[0])));

		TooltipEvents.register();
		KeybindEvents.register();
		ClientRenderUtils.setClientPlayerSupplier(() -> Minecraft.getInstance().player);
	}
}
