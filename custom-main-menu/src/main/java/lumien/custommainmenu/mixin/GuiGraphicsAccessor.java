//#if mc >= 12111
package lumien.custommainmenu.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
//#if mc >= 260000
import net.minecraft.client.renderer.state.gui.GuiRenderState;
//#else
import net.minecraft.client.gui.render.state.GuiRenderState;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiGraphicsExtractor.class)
public interface GuiGraphicsAccessor {
	@Accessor("guiRenderState")
	GuiRenderState custommainmenu$renderState();
}
//#endif
