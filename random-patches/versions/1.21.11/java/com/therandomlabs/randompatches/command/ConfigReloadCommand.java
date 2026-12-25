package com.therandomlabs.randompatches.command;

import com.mojang.brigadier.CommandDispatcher;
import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.util.Compat;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public final class ConfigReloadCommand {
	private ConfigReloadCommand() {}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		String name = RandomPatches.config().misc.configReloadCommand;
		if (name.isEmpty()) return;
		dispatcher.register(Commands.literal(name).requires(Commands.hasPermission(Commands.LEVEL_OWNERS)).executes(context -> {
			RandomPatches.reloadConfig();
			context.getSource().sendSuccess(() -> Compat.literal("RandomPatches configuration reloaded!"), true);
			return 1;
		}));
	}
}
