package com.therandomlabs.randompatches.mixin.client;

import com.mojang.serialization.Lifecycle;
import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import net.minecraft.world.level.storage.WorldData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(WorldOpenFlows.class)
public abstract class WorldOpenFlowsMixin {
	//#if forge
	@Redirect(method = "doLoadLevel(Lnet/minecraft/client/gui/screens/Screen;Ljava/lang/String;ZZZ)V", remap = false,
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/WorldData;worldGenSettingsLifecycle()Lcom/mojang/serialization/Lifecycle;", remap = true))
	//#else
	@Redirect(method = "doLoadLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/WorldData;worldGenSettingsLifecycle()Lcom/mojang/serialization/Lifecycle;"))
	//#endif
	private Lifecycle randompatches$load(WorldData data) {
		return RandomPatches.config().client.disableExperimentalSettingsWarning ? Lifecycle.stable() : data.worldGenSettingsLifecycle();
	}

	@ModifyVariable(method = "confirmWorldCreation", at = @At("HEAD"), argsOnly = true)
	private static Lifecycle randompatches$create(Lifecycle lifecycle) {
		return RandomPatches.config().client.disableExperimentalSettingsWarning ? Lifecycle.stable() : lifecycle;
	}
}
