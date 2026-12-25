package com.therandomlabs.randompatches.mixin.client;

import com.therandomlabs.randompatches.client.RPKeys;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** "Press ... to dismount" */
@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
	@Redirect(method = "handleSetEntityPassengersPacket", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/KeyMapping;getTranslatedKeyMessage()Lnet/minecraft/network/chat/Component;"))
	private Component randompatches$dismountKey(KeyMapping sneak) {
		return (RPKeys.DISMOUNT == null ? sneak : RPKeys.DISMOUNT).getTranslatedKeyMessage();
	}
}
