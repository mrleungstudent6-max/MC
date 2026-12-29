package com.therandomlabs.randompatches.mixin.datafixerupper;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.DataFixerBuilder;
import com.therandomlabs.randompatches.util.FakeDataFixer;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.util.datafix.DataFixers;

@Mixin(DataFixers.class)
public abstract class DataFixersMixin {
	@Unique
	private static DataFixer randompatches$fake;

	@Inject(method = "addFixers", at = @At("HEAD"), cancellable = true)
	private static void randompatches$noFixers(DataFixerBuilder builder, CallbackInfo info) {
		info.cancel();
	}

	@Inject(method = "getDataFixer", at = @At("HEAD"), cancellable = true)
	private static void randompatches$fakeFixer(CallbackInfoReturnable<DataFixer> info) {
		if (randompatches$fake == null) randompatches$fake = new FakeDataFixer();
		info.setReturnValue(randompatches$fake);
	}

	@Inject(method = "optimize", at = @At("HEAD"), cancellable = true)
	private static void randompatches$nothingToOptimize(Set<DSL.TypeReference> types, CallbackInfoReturnable<CompletableFuture<?>> info) {
		info.setReturnValue(CompletableFuture.completedFuture(null));
	}
}
