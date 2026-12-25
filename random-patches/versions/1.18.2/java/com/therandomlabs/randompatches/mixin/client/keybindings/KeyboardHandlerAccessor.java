package com.therandomlabs.randompatches.mixin.client.keybindings;

import net.minecraft.client.KeyboardHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(KeyboardHandler.class)
public interface KeyboardHandlerAccessor {
	@Accessor("handledDebugKey")
	boolean randompatches$handledDebugKey();

	@Accessor("handledDebugKey")
	void randompatches$setHandledDebugKey(boolean handled);
}
