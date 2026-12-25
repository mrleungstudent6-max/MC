package com.therandomlabs.randompatches.util;

import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
//#if mc < 11900
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
//#endif

/** Common code (both sides) whose name depends on the Minecraft version. */
public final class Compat {
	private Compat() {}

	public static Component literal(String text) {
		//#if mc >= 11900
		return Component.literal(text);
		//#else
		return new TextComponent(text);
		//#endif
	}

	public static Component translatable(String key) {
		//#if mc >= 11900
		return Component.translatable(key);
		//#else
		return new TranslatableComponent(key);
		//#endif
	}

	public static String minecraftVersion() {
		//#if mc >= 12111
		return SharedConstants.getCurrentVersion().name();
		//#else
		return SharedConstants.getCurrentVersion().getName();
		//#endif
	}
}
