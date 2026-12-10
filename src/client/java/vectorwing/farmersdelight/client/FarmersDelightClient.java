package vectorwing.farmersdelight.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.BoneMealItem;
import vectorwing.farmersdelight.common.network.payload.RichSoilBoostParticlesPayload;
import vectorwing.farmersdelight.common.utility.ClientRenderUtils;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.blockentity.HangingSignRenderer;
import net.minecraft.client.renderer.blockentity.StandingSignRenderer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.core.WritableRegistry;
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
import vectorwing.farmersdelight.client.renderer.SkilletItemModel;
import vectorwing.farmersdelight.client.renderer.SkilletRenderer;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.client_shared.CookingPotTooltipComponent;
import vectorwing.farmersdelight.common.registry.*;

@SuppressWarnings({"unchecked", "rawtypes"})
public class FarmersDelightClient implements ClientModInitializer
{
	@Override
	public void onInitializeClient() {
		// Block entity renderers (render-state based in 26.4)
		WritableRegistry beRenderers = (WritableRegistry) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER;
		BlockEntityRenderers.register(beRenderers, ModBlockEntityTypes.STOVE.get(), DefaultStoveRenderer::new);
		BlockEntityRenderers.register(beRenderers, ModBlockEntityTypes.CUTTING_BOARD.get(), CuttingBoardRenderer::new);
		BlockEntityRenderers.register(beRenderers, ModBlockEntityTypes.SKILLET.get(), SkilletRenderer::new);
		// Canvas signs: the sign body is a block model now (assets/farmersdelight/blockstates), vanilla renderers only draw the text.
		BlockEntityRenderers.register(beRenderers, ModBlockEntityTypes.CANVAS_SIGN.get(), StandingSignRenderer::new);
		BlockEntityRenderers.register(beRenderers, ModBlockEntityTypes.HANGING_CANVAS_SIGN.get(), HangingSignRenderer::new);

		// Item model types (client registries are frozen only after client mod init, see Fabric registry sync)
		Registry.register(BuiltInClientRegistries.ITEM_MODEL_TYPE, Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "skillet"), SkilletItemModel.Unbaked.MAP_CODEC);

		// Entity renderers
		EntityRenderers.register((WritableRegistry) BuiltInClientRegistries.ENTITY_RENDERER, ModEntityTypes.ROTTEN_TOMATO.get(), ThrownItemRenderer::new);

		// Screens
		MenuScreens.register((WritableRegistry) BuiltInClientRegistries.MENU_SCREEN, ModMenuTypes.COOKING_POT.get(), CookingPotScreen::new);

		// Particles
		ParticleProviderRegistry particles = ParticleProviderRegistry.getInstance();
		particles.register(ModParticleTypes.STEAM.get(), SteamParticle.Factory::new);
		particles.register(ModParticleTypes.STAR.get(), StarParticle.Factory::new);
		particles.register(ModParticleTypes.SPARKLE.get(), SparkleParticle.Factory::new);

		// Tooltip image
		ClientTooltipComponentCallback.EVENT.register(component ->
				component instanceof CookingPotTooltipComponent pot ? new CookingPotTooltip(pot) : null);
		TooltipEvents.register();

		// HUD
		HUDOverlays.register();

		// Input
		KeybindEvents.register();

		// Shared helpers that need the client player / client-side packet receivers
		ClientRenderUtils.setClientPlayerSupplier(() -> Minecraft.getInstance().player);
		ClientPlayNetworking.registerGlobalReceiver(RichSoilBoostParticlesPayload.TYPE,
				(payload, context) -> BoneMealItem.addGrowthParticles(context.client().level, payload.pos(), 15));

		// Recipe book is registered via mixins; block render layers (26.4 derives chunk layers from model textures; verify in game).
	}
}
