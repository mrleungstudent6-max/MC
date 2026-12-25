package com.therandomlabs.randompatches.mixin;

import com.mojang.brigadier.CommandDispatcher;
import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Commands.class)
public abstract class CommandsMixin {
	@Shadow
	@Final
	private CommandDispatcher<CommandSourceStack> dispatcher;

	@Inject(method = "<init>", at = @At("TAIL"))
	private void randompatches$register(CallbackInfo info) {
		String name = RandomPatches.config().misc.configReloadCommand;
		if (name.isEmpty()) return;
		dispatcher.register(Commands.literal(name).requires(Commands.hasPermission(Commands.LEVEL_OWNERS)).executes(context -> {
			RandomPatches.reloadConfig();
			context.getSource().sendSuccess(() -> Component.literal("RandomPatches configuration reloaded!"), true);
			return 1;
		}));
	}
}
