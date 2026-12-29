package com.therandomlabs.randompatches.mixin.datafixerupper;

import com.mojang.datafixers.DataFixer;
import com.therandomlabs.randompatches.util.FakeDataFixer;
import net.minecraft.util.datafix.DataFixers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DataFixers.class)
public abstract class DataFixersMixin {
	@Inject(method = "createFixerUpper", at = @At("HEAD"), cancellable = true)
	private static void randompatches$disable(CallbackInfoReturnable<DataFixer> info) {
		info.setReturnValue(new FakeDataFixer());
	}
}
