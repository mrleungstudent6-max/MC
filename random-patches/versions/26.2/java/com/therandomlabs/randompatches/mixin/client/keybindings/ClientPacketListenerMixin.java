package com.therandomlabs.randompatches.mixin.client.keybindings;

import com.therandomlabs.randompatches.client.RPKeyMappings;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
	@Redirect(method = "handleSetEntityPassengersPacket", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;getTranslatedKeyMessage()Lnet/minecraft/network/chat/Component;"))
	private Component randompatches$dismountKey(KeyMapping shift) {
		return (RPKeyMappings.DISMOUNT == null ? shift : RPKeyMappings.DISMOUNT).getTranslatedKeyMessage();
	}
}
