package lumien.custommainmenu.compat;

import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.screens.Screen;
//#if mc >= 12001
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#else
import com.mojang.blaze3d.vertex.PoseStack;
//#endif
//#if mc >= 12109
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//#endif
//#if mc >= 260300
import com.mojang.blaze3d.platform.InputConstants;
//#endif

/** Hides how screens are drawn and get input in the different versions. */
public abstract class BaseScreen extends Screen {
	private static final int KEY_R = 82;

	protected BaseScreen(String title) {
		super(Compat.literal(title));
	}

	/** Drawn below the buttons. */
	protected abstract void drawBehind(Gfx gfx, int mouseX, int mouseY);

	/** Drawn above the buttons. */
	protected void drawFront(Gfx gfx, int mouseX, int mouseY) {}

	/** A left click that hit no button. */
	protected boolean clicked(double mouseX, double mouseY) {
		return false;
	}

	/** Ctrl + R */
	protected boolean reloadPressed() {
		return false;
	}

	protected void addButton(AbstractButton button) {
		//#if mc >= 11802
		addRenderableWidget(button);
		//#else
		super.addButton(button);
		//#endif
	}

	//#if mc >= 260401
	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		drawBehind(new Gfx(graphics), graphics.mouseX(), graphics.mouseY());
	}

	protected void drawVanillaBackground(Gfx gfx) {
		super.extractBackground(gfx.graphics);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		drawFront(new Gfx(graphics), graphics.mouseX(), graphics.mouseY());
	}
	//#elif mc >= 260000
	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		drawBehind(new Gfx(graphics), mouseX, mouseY);
	}

	protected void drawVanillaBackground(Gfx gfx) {
		super.extractBackground(gfx.graphics, 0, 0, 0);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		drawFront(new Gfx(graphics), mouseX, mouseY);
	}
	//#elif mc >= 12101
	@Override
	public void renderBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		drawBehind(new Gfx(graphics), mouseX, mouseY);
	}

	protected void drawVanillaBackground(Gfx gfx) {
		super.renderBackground(gfx.graphics, 0, 0, 0);
	}

	@Override
	public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		drawFront(new Gfx(graphics), mouseX, mouseY);
	}
	//#elif mc >= 12001
	protected void drawVanillaBackground(Gfx gfx) {
		renderBackground(gfx.graphics);
	}

	@Override
	public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		drawBehind(new Gfx(graphics), mouseX, mouseY);
		super.render(graphics, mouseX, mouseY, partialTick);
		drawFront(new Gfx(graphics), mouseX, mouseY);
	}
	//#else
	protected void drawVanillaBackground(Gfx gfx) {
		renderBackground(gfx.pose);
	}

	@Override
	public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
		drawBehind(new Gfx(pose), mouseX, mouseY);
		super.render(pose, mouseX, mouseY, partialTick);
		drawFront(new Gfx(pose), mouseX, mouseY);
	}
	//#endif

	//#if mc >= 12109
	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		return super.mouseClicked(event, doubleClick) || event.button() == Compat.LEFT_BUTTON && clicked(event.x(), event.y());
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		//#if mc >= 260300
		boolean reload = event.key() == InputConstants.KEY_R;
		//#else
		boolean reload = event.key() == KEY_R;
		//#endif
		return reload && event.hasControlDown() && reloadPressed() || super.keyPressed(event);
	}
	//#else
	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		return super.mouseClicked(mouseX, mouseY, button) || button == Compat.LEFT_BUTTON && clicked(mouseX, mouseY);
	}

	@Override
	public boolean keyPressed(int key, int scanCode, int modifiers) {
		return key == KEY_R && hasControlDown() && reloadPressed() || super.keyPressed(key, scanCode, modifiers);
	}
	//#endif
}
