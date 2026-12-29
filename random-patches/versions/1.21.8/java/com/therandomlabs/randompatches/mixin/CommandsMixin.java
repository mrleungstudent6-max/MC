package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import com.mojang.brigadier.CommandDispatcher;
import com.therandomlabs.randompatches.util.Compat;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

@Mixin(Commands.class)
public abstract class CommandsMixin {
	@Shadow
	@Final
	private CommandDispatcher<CommandSourceStack> dispatcher;

	@Inject(method = "<init>", at = @At("TAIL"))
	private void randompatches$register(CallbackInfo info) {
		String name = RandomPatches.config().misc.configReloadCommand;
		if (name.isEmpty() || name.indexOf(' ') != -1) return;
		dispatcher.register(Commands.literal(name).requires(source -> source.hasPermission(4)).executes(context -> {
			RandomPatches.reloadConfig();
			context.getSource().sendSuccess(() -> Compat.literal("RandomPatches configuration reloaded!"), true);
			return 1;
		}));
	}
}
