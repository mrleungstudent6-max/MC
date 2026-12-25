package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import com.mojang.serialization.Lifecycle;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import net.minecraft.world.level.storage.WorldData;

@Mixin(WorldOpenFlows.class)
public abstract class WorldOpenFlowsMixin {
	/** true = no confirmation */
	@ModifyVariable(method = "confirmWorldCreation", at = @At("HEAD"), argsOnly = true)
	private static boolean randompatches$create(boolean confirmed) {
		return confirmed || RandomPatches.config().client.disableExperimentalSettingsWarning;
	}

	@Redirect(method = "openWorldCheckWorldStemCompatibility", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/storage/WorldData;worldGenSettingsLifecycle()Lcom/mojang/serialization/Lifecycle;"))
	private Lifecycle randompatches$open(WorldData data) {
		return RandomPatches.config().client.disableExperimentalSettingsWarning ? Lifecycle.stable() : data.worldGenSettingsLifecycle();
	}
}
