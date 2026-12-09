package vectorwing.farmersdelight.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.block.entity.container.CookingPotMenu;
import vectorwing.farmersdelight.common.utility.TextUtils;

/**
 * TODO(port): the recipe book (CookingPotRecipeBookComponent, ImageButton toggle, ghost recipes) is not ported yet;
 * 26.4 recipe book classes were reworked (see BLUEPRINT section 5). The custom meal-slot tooltip ("served on") is also pending.
 */
public class CookingPotScreen extends AbstractContainerScreen<CookingPotMenu>
{
	private static final Identifier BACKGROUND_TEXTURE = Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "textures/gui/cooking_pot.png");
	private static final int HEAT_X = 47, HEAT_Y = 55, HEAT_W = 17, HEAT_H = 15;
	private static final int ARROW_X = 89, ARROW_Y = 25, ARROW_H = 17;

	public CookingPotScreen(CookingPotMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 176, 166);
	}

	@Override
	protected void init() {
		super.init();
		this.titleLabelX = 28;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		graphics.blit(GuiPipeline.TEXTURED, BACKGROUND_TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);

		if (this.menu.isHeated()) {
			graphics.blit(GuiPipeline.TEXTURED, BACKGROUND_TEXTURE, this.leftPos + HEAT_X, this.topPos + HEAT_Y, 176.0F, 0.0F, HEAT_W, HEAT_H, 256, 256);
		}

		int l = this.menu.getCookProgressionScaled();
		graphics.blit(GuiPipeline.TEXTURED, BACKGROUND_TEXTURE, this.leftPos + ARROW_X, this.topPos + ARROW_Y, 176.0F, 15.0F, l + 1, ARROW_H, 256, 256);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		double mouseX = this.minecraft.mouseHandler.getScaledXPos(this.minecraft.getWindow());
		double mouseY = this.minecraft.mouseHandler.getScaledYPos(this.minecraft.getWindow());
		if (this.isHovering(HEAT_X, HEAT_Y, HEAT_W, HEAT_H, mouseX, mouseY)) {
			String key = "cooking_pot." + (this.menu.isHeated() ? "heated" : "not_heated");
			graphics.setTooltipForNextFrame(this.font, TextUtils.container(key), (int) mouseX, (int) mouseY);
		}
	}
}
