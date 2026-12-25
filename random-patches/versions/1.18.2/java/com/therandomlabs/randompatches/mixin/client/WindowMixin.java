package com.therandomlabs.randompatches.mixin.client;

import com.mojang.blaze3d.platform.Window;
import com.therandomlabs.randompatches.client.WindowIcon;
import java.io.InputStream;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Window.class)
public abstract class WindowMixin {
	@ModifyVariable(method = "setIcon", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private InputStream randompatches$icon16(InputStream vanilla) {
		return WindowIcon.open(16, vanilla);
	}

	@ModifyVariable(method = "setIcon", at = @At("HEAD"), argsOnly = true, ordinal = 1)
	private InputStream randompatches$icon32(InputStream vanilla) {
		return WindowIcon.open(32, vanilla);
	}
}
