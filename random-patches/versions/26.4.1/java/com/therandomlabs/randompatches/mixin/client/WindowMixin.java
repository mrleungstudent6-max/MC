package com.therandomlabs.randompatches.mixin.client;

import com.mojang.blaze3d.platform.Window;
import com.therandomlabs.randompatches.client.WindowIcon;
import java.io.InputStream;
import java.util.List;
import net.minecraft.server.packs.resources.IoSupplier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Window.class)
public abstract class WindowMixin implements WindowIcon.Target {
	@Shadow
	private void setIcon(List<IoSupplier<InputStream>> icons) {}

	@Override
	public void randompatches$setIcon(List<IoSupplier<InputStream>> icons) {
		setIcon(icons);
	}

	@ModifyVariable(method = "setIcon(Ljava/util/List;)V", at = @At("HEAD"), argsOnly = true)
	private List<IoSupplier<InputStream>> randompatches$customIcon(List<IoSupplier<InputStream>> icons) {
		List<IoSupplier<InputStream>> custom = WindowIcon.icons();
		return custom.isEmpty() ? icons : custom;
	}
}
