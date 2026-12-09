package vectorwing.farmersdelight.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;
import org.jspecify.annotations.Nullable;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.block.state.CanvasSign;

public class HangingCanvasSignEditScreen extends AbstractSignEditScreen
{
	private final Identifier texture;

	public HangingCanvasSignEditScreen(SignBlockEntity sign, SignTextSlot slot, boolean shouldFilter) {
		super(sign, slot, shouldFilter, Component.translatable("hanging_sign.edit"));
		@Nullable DyeColor dye = sign.getBlockState().getBlock() instanceof CanvasSign canvasSign ? canvasSign.getBackgroundColor() : null;
		this.texture = Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "textures/gui/hanging_signs/canvas" + (dye != null ? "_" + dye.getName() : "") + ".png");
	}

	@Override
	protected void extractSignBackground(GuiGraphicsExtractor graphics) {
		graphics.pose().scale(4.5F, 4.5F);
		graphics.blit(GuiPipeline.TEXTURED, this.texture, -8, -16, 0.0F, 0.0F, 16, 16, 16, 16);
	}

	@Override
	protected int getSignTextYOffset() {
		return -22;
	}

	@Override
	protected int getSignTextSpacing() {
		return 9;
	}
}
