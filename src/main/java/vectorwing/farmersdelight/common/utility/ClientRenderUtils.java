package vectorwing.farmersdelight.common.utility;

import net.minecraft.world.entity.player.Player;

import java.util.function.Supplier;

/**
 * Util for helping with rendering elements across the mod. The main source set cannot reference client classes,
 * so the client entrypoint injects the local player supplier.
 */
public class ClientRenderUtils
{
	private static Supplier<Player> clientPlayerSupplier = () -> null;

	public static void setClientPlayerSupplier(Supplier<Player> supplier) {
		clientPlayerSupplier = supplier;
	}

	public static boolean isCursorInsideBounds(int iconX, int iconY, int iconWidth, int iconHeight, double cursorX, double cursorY) {
		return iconX <= cursorX && cursorX < iconX + iconWidth && iconY <= cursorY && cursorY < iconY + iconHeight;
	}

	/** May return null on a dedicated server or before the client player exists. */
	public static Player getClientPlayerHack() {
		return clientPlayerSupplier.get();
	}
}
