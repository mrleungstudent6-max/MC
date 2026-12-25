package com.therandomlabs.randompatches.mixin;

import com.mojang.brigadier.CommandDispatcher;
import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.util.Compat;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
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
	private void randompatches$registerReload(Commands.CommandSelection selection, CommandBuildContext context, CallbackInfo info) {
		String name = RandomPatches.config().misc.configReloadCommand;
		if (name.isEmpty()) return;
		dispatcher.register(Commands.literal(name).requires(Commands.hasPermission(Commands.LEVEL_OWNERS)).executes(command -> {
			RandomPatches.reloadConfig();
			command.getSource().sendSuccess(() -> Compat.literal("RandomPatches configuration reloaded!"), true);
			return 1;
		}));
	}
}
