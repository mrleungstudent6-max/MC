package com.therandomlabs.randompatches.mixin;

import com.mojang.brigadier.CommandDispatcher;
import com.therandomlabs.randompatches.util.ReloadCommand;
import java.util.function.Consumer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Commands.class)
public abstract class CommandsMixin {
	@ModifyVariable(method = "<init>(Ljava/util/function/Consumer;)V", at = @At("HEAD"), argsOnly = true)
	private static Consumer<CommandDispatcher<CommandSourceStack>> randompatches$register(Consumer<CommandDispatcher<CommandSourceStack>> registration) {
		return registration.andThen(ReloadCommand::register);
	}
}
