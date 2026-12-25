package lumien.custommainmenu.compat;

import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.sounds.SoundManager;
//#if mc >= 12001
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#else
import com.mojang.blaze3d.vertex.PoseStack;
//#endif
//#if mc >= 11802
import net.minecraft.client.gui.narration.NarrationElementOutput;
//#endif
//#if mc >= 12111
import net.minecraft.client.input.InputWithModifiers;
//#endif

/** Button that draws itself. */
public abstract class BaseButton extends AbstractButton {
	private boolean hover;

	protected BaseButton(int x, int y, int width, int height, String narration) {
		super(x, y, width, height, Compat.literal(narration));
	}

	protected abstract void press();

	protected abstract void draw(Gfx gfx, int x, int y, boolean hovered);

	protected void hoverStarted() {}

	/** Replacement for the click sound, or null for the normal one. */
	protected String pressSound() {
		return null;
	}

	/** Under the mouse or selected with the keyboard. */
	public boolean hovered() {
		return hover && visible;
	}

	private void drawAt(Gfx gfx, int mouseX, int mouseY) {
		//#if mc >= 12001
		int left = getX(), top = getY();
		//#else
		int left = x, top = y;
		//#endif
		boolean now = mouseX >= left && mouseY >= top && mouseX < left + width && mouseY < top + height || isFocused();
		if (now && !hover) hoverStarted();
		hover = now;
		draw(gfx, left, top, now);
	}

	@Override
	public void playDownSound(SoundManager sounds) {
		String sound = pressSound();
		if (sound != null) Compat.playSound(sound);
		else super.playDownSound(sounds);
	}

	//#if mc >= 12111
	@Override
	public void onPress(InputWithModifiers input) {
		press();
	}
	//#else
	@Override
	public void onPress() {
		press();
	}
	//#endif

	//#if mc >= 260401
	@Override
	protected void extractContents(GuiGraphicsExtractor graphics) {
		drawAt(new Gfx(graphics), graphics.mouseX(), graphics.mouseY());
	}
	//#elif mc >= 260000
	@Override
	protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		drawAt(new Gfx(graphics), mouseX, mouseY);
	}
	//#elif mc >= 12111
	@Override
	protected void renderContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		drawAt(new Gfx(graphics), mouseX, mouseY);
	}
	//#elif mc >= 12001
	@Override
	protected void renderWidget(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		drawAt(new Gfx(graphics), mouseX, mouseY);
	}
	//#else
	@Override
	public void renderButton(PoseStack pose, int mouseX, int mouseY, float partialTick) {
		drawAt(new Gfx(pose), mouseX, mouseY);
	}
	//#endif

	//#if mc >= 12001
	@Override
	protected void updateWidgetNarration(NarrationElementOutput output) {
		defaultButtonNarrationText(output);
	}
	//#elif mc >= 11802
	@Override
	public void updateNarration(NarrationElementOutput output) {
		defaultButtonNarrationText(output);
	}
	//#endif
}
