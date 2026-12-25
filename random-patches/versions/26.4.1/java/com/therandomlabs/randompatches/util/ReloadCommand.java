package com.therandomlabs.randompatches.util;

import com.mojang.brigadier.CommandDispatcher;
import com.therandomlabs.randompatches.RandomPatches;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;

public final class ReloadCommand {
	private ReloadCommand() {}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		String name = RandomPatches.config().misc.configReloadCommand;
		if (name.isEmpty()) return;
		dispatcher.register(Commands.literal(name)
				.requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_OWNER)))
				.executes(context -> {
					RandomPatches.reloadConfig();
					context.getSource().sendSuccess(() -> Compat.literal("RandomPatches configuration reloaded!"), true);
					return 1;
				}));
	}
}
