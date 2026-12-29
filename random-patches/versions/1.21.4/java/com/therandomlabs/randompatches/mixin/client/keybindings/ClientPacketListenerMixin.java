package com.therandomlabs.randompatches.mixin.client.keybindings;

import com.therandomlabs.randompatches.RandomPatches;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import com.therandomlabs.randompatches.client.KeyBindingHandler;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
	@Redirect(method = "handleSetEntityPassengersPacket", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/KeyMapping;getTranslatedKeyMessage()Lnet/minecraft/network/chat/Component;"))
	private Component randompatches$dismountKey(KeyMapping sneak) {
		return (KeyBindingHandler.DISMOUNT == null ? sneak : KeyBindingHandler.DISMOUNT).getTranslatedKeyMessage();
	}
}
