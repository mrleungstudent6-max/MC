package lumien.custommainmenu.mixin;

import lumien.custommainmenu.config.Options;
import lumien.custommainmenu.gui.ConfigButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** While the custom menu is switched off, the normal title screen gets the config button, so it can be switched on again. */
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
	private TitleScreenMixin(Component title) {
		super(title);
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void custommainmenu$addConfigButton(CallbackInfo info) {
		if (Options.ENABLED.get() || !Options.CONFIG_BUTTON.get()) return;
		//#if mc >= 11802
		addRenderableWidget(new ConfigButton(this, width));
		//#else
		addButton(new ConfigButton(this, width));
		//#endif
	}
}
