package com.therandomlabs.randompatches.mixin.datafixerupper;

import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.DataFixerBuilder;
import com.therandomlabs.randompatches.util.FakeDataFixer;
import net.minecraft.util.datafix.DataFixers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DataFixers.class)
public abstract class DataFixersMixin {
	/** Building and optimizing the fixes is what takes time and memory. */
	@Inject(method = "addFixers", at = @At("HEAD"), cancellable = true)
	private static void randompatches$noFixes(DataFixerBuilder builder, CallbackInfo info) {
		info.cancel();
	}

	@Inject(method = "getDataFixer", at = @At("HEAD"), cancellable = true)
	private static void randompatches$fakeFixer(CallbackInfoReturnable<DataFixer> info) {
		info.setReturnValue(FakeDataFixer.INSTANCE);
	}
}
