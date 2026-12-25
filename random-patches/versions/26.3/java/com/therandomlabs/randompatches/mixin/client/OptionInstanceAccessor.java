package com.therandomlabs.randompatches.mixin.client;

import net.minecraft.client.OptionInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(OptionInstance.class)
public interface OptionInstanceAccessor {
	@Mutable
	@Accessor("values")
	void randompatches$setValues(OptionInstance.ValueSet<?> values);
}
