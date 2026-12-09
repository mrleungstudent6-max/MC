package vectorwing.farmersdelight.client.gui;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.Configuration;
import vectorwing.farmersdelight.common.registry.ModEffects;

import java.util.Random;

/**
 * Credits to squeek502 (AppleSkin) for the implementation reference!
 * <a href="https://www.curseforge.com/minecraft/mc-mods/appleskin">...</a>
 */
public class HUDOverlays
{
	/**
	 * Vanilla 26.4 draws hearts and food at guiHeight - 39 (Hud#extractPlayerHealth, yLineBase) regardless of armor.
	 * Upstream read Gui#leftHeight/rightHeight, which no longer exist.
	 * TODO(verify): when riding a vehicle with hearts, vanilla moves the food bar up by 10.
	 */
	private static final int ICONS_OFFSET = 39;

	private static final Identifier MOD_ICONS_TEXTURE = Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "textures/gui/fd_icons.png");

	public static void register() {
		HudElementRegistry.attachElementAfter(VanillaHudElements.HEALTH_BAR, ComfortOverlay.ID, new ComfortOverlay());
		HudElementRegistry.attachElementAfter(VanillaHudElements.FOOD_BAR, NourishmentOverlay.ID, new NourishmentOverlay());
	}

	public static abstract class BaseOverlay implements HudElement
	{
		public abstract void render(Minecraft mc, Player player, GuiGraphicsExtractor graphics, int left, int right, int top, int guiTicks);

		@Override
		public final void extractRenderState(GuiGraphicsExtractor graphics) {
			Minecraft minecraft = Minecraft.getInstance();
			if (minecraft.player == null || !shouldRenderOverlay(minecraft, minecraft.player, graphics))
				return;

			int top = graphics.guiHeight();
			int left = graphics.guiWidth() / 2 - 91; // left of health bar
			int right = graphics.guiWidth() / 2 + 91; // right of food bar
			render(minecraft, minecraft.player, graphics, left, right, top, minecraft.gui.hud.getGuiTicks());
		}

		public boolean shouldRenderOverlay(Minecraft minecraft, Player player, GuiGraphicsExtractor graphics) {
			return minecraft.gameMode != null && minecraft.gameMode.canHurtPlayer();
		}
	}

	public static class NourishmentOverlay extends BaseOverlay
	{
		public static final Identifier ID = Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "nourishment");

		@Override
		public void render(Minecraft minecraft, Player player, GuiGraphicsExtractor graphics, int left, int right, int top, int guiTicks) {
			FoodData stats = player.getFoodData();
			boolean isPlayerHealingWithSaturation =
					// TODO(verify): upstream also checked the natural regeneration game rule; GameRules are server-side only in 26.4.
					player.getHealth() < player.getMaxHealth()
							&& stats.getSaturationLevel() > 0.0;

			if (player.getEffect(ModEffects.NOURISHMENT) != null) {
				drawNourishmentOverlay(stats, minecraft, graphics, right, top - ICONS_OFFSET, isPlayerHealingWithSaturation);
			}
		}

		@Override
		public boolean shouldRenderOverlay(Minecraft mc, Player player, GuiGraphicsExtractor graphics) {
			return super.shouldRenderOverlay(mc, player, graphics) && Configuration.ENABLE_NOURISHMENT_HUNGER_OVERLAY.get();
		}
	}

	public static class ComfortOverlay extends BaseOverlay
	{
		public static final Identifier ID = Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "comfort");

		@Override
		public void render(Minecraft minecraft, Player player, GuiGraphicsExtractor graphics, int left, int right, int top, int guiTicks) {
			FoodData stats = player.getFoodData();
			boolean isPlayerEligibleForComfort = stats.getSaturationLevel() == 0.0F
					&& player.getHealth() < player.getMaxHealth()
					&& !player.hasEffect(MobEffects.REGENERATION);

			if (player.getEffect(ModEffects.COMFORT) != null && isPlayerEligibleForComfort) {
				drawComfortOverlay(player, minecraft, graphics, left, top - ICONS_OFFSET);
			}
		}

		@Override
		public boolean shouldRenderOverlay(Minecraft mc, Player player, GuiGraphicsExtractor graphics) {
			return super.shouldRenderOverlay(mc, player, graphics) && Configuration.ENABLE_COMFORT_HEALTH_OVERLAY.get();
		}
	}

	public static void drawNourishmentOverlay(FoodData foodData, Minecraft minecraft, GuiGraphicsExtractor graphics, int right, int top, boolean naturalHealing) {
		float saturation = foodData.getSaturationLevel();
		int foodLevel = foodData.getFoodLevel();
		int ticks = minecraft.gui.hud.getGuiTicks();
		Random rand = new Random();
		rand.setSeed(ticks * 312871L);

		for (int j = 0; j < 10; ++j) {
			int x = right - j * 8 - 9;
			int y = top;

			if (saturation <= 0.0F && ticks % (foodLevel * 3 + 1) == 0) {
				y = top + (rand.nextInt(3) - 1);
			}

			// Background texture
			graphics.blit(GuiPipeline.TEXTURED, MOD_ICONS_TEXTURE, x, y, 0, 0, 9, 9, 256, 256);

			float effectiveHungerOfBar = (foodData.getFoodLevel()) / 2.0F - j;
			int naturalHealingOffset = naturalHealing ? 18 : 0;

			// Gilded hunger icons
			if (effectiveHungerOfBar >= 1)
				graphics.blit(GuiPipeline.TEXTURED, MOD_ICONS_TEXTURE, x, y, 18 + naturalHealingOffset, 0, 9, 9, 256, 256);
			else if (effectiveHungerOfBar >= .5)
				graphics.blit(GuiPipeline.TEXTURED, MOD_ICONS_TEXTURE, x, y, 9 + naturalHealingOffset, 0, 9, 9, 256, 256);
		}
	}

	public static void drawComfortOverlay(Player player, Minecraft minecraft, GuiGraphicsExtractor graphics, int left, int top) {
		int ticks = minecraft.gui.hud.getGuiTicks();
		Random rand = new Random();
		rand.setSeed(ticks * 312871L);

		int health = Mth.ceil(player.getHealth());
		float absorb = Mth.ceil(player.getAbsorptionAmount());
		AttributeInstance attrMaxHealth = player.getAttribute(Attributes.MAX_HEALTH);
		float healthMax = (float) attrMaxHealth.getValue();

		int regen = -1;
		if (player.hasEffect(MobEffects.REGENERATION)) regen = ticks % 25;

		int healthRows = Mth.ceil((healthMax + absorb) / 2.0F / 10.0F);
		int rowHeight = Math.max(10 - (healthRows - 2), 3);

		int comfortSheen = ticks % 50;
		int comfortHeartFrame = comfortSheen % 2;
		int[] textureWidth = {5, 9};

		int healthMaxSingleRow = Mth.ceil(Math.min(healthMax, 20) / 2.0F);

		int leftHeightOffset = ((healthRows - 1) * rowHeight); // This keeps the overlay on the bottommost row of hearts
		for (int i = 0; i < healthMaxSingleRow; ++i) {
			int column = i % 10;
			int x = left + column * 8;
			int y = top + leftHeightOffset;
			if (health <= 4) y += rand.nextInt(2);
			if (i == regen) y -= 2;

			if (column == comfortSheen / 2) {
				graphics.blit(GuiPipeline.TEXTURED, MOD_ICONS_TEXTURE, x, y, 0, 9, textureWidth[comfortHeartFrame], 9, 256, 256);
			}
			if (column == (comfortSheen / 2) - 1 && comfortHeartFrame == 0) {
				graphics.blit(GuiPipeline.TEXTURED, MOD_ICONS_TEXTURE, x + 5, y, 5, 9, 4, 9, 256, 256);
			}
		}
	}
}
