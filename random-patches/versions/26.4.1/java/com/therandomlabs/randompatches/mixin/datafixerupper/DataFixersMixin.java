package com.therandomlabs.randompatches.mixin.datafixerupper;

import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.DataFixerBuilder;
import com.therandomlabs.randompatches.util.FakeDataFixer;
import java.util.concurrent.CompletableFuture;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.filefix.FileFixerUpper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Only applied if DataFixerUpper is disabled in the config. */
@Mixin(DataFixers.class)
public abstract class DataFixersMixin {
	@Unique private static final DataFixer RANDOMPATCHES$FAKE = new FakeDataFixer();

	@Redirect(method = "<clinit>", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/util/datafix/DataFixers;addFixers(Lcom/mojang/datafixers/DataFixerBuilder;Lnet/minecraft/util/filefix/FileFixerUpper$Builder;)V"))
	private static void randompatches$noFixers(DataFixerBuilder fixers, FileFixerUpper.Builder fileFixers) {}

	@Inject(method = "getDataFixer", at = @At("HEAD"), cancellable = true)
	private static void randompatches$fakeFixer(CallbackInfoReturnable<DataFixer> info) {
		info.setReturnValue(RANDOMPATCHES$FAKE);
	}

	@Inject(method = "optimize", at = @At("HEAD"), cancellable = true)
	private static void randompatches$nothingToOptimize(CallbackInfoReturnable<CompletableFuture<?>> info) {
		info.setReturnValue(CompletableFuture.completedFuture(null));
	}
}
