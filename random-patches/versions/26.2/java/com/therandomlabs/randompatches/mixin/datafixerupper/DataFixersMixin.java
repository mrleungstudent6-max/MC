package com.therandomlabs.randompatches.mixin.datafixerupper;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixer;
import com.therandomlabs.randompatches.util.FakeDataFixer;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.util.datafix.DataFixers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DataFixers.class)
public abstract class DataFixersMixin {
	@Inject(method = "getDataFixer", at = @At("HEAD"), cancellable = true)
	private static void randompatches$fakeFixer(CallbackInfoReturnable<DataFixer> info) {
		info.setReturnValue(FakeDataFixer.INSTANCE);
	}

	/** This is what needs most of the time and memory. */
	@Inject(method = "optimize", at = @At("HEAD"), cancellable = true)
	private static void randompatches$skipOptimization(Set<DSL.TypeReference> types, CallbackInfoReturnable<CompletableFuture<?>> info) {
		info.setReturnValue(CompletableFuture.completedFuture(null));
	}
}
