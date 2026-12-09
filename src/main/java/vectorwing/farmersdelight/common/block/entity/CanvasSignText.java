package vectorwing.farmersdelight.common.block.entity;

import com.mojang.logging.LogUtils;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import org.slf4j.Logger;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

/**
 * 26.4 made SignBlockEntity#frontText/backText private and removed createDefaultSignText(). Canvas signs with a dark
 * background start with white text, so the initial text is set reflectively from the constructor (the game is
 * unobfuscated, so the Mojang field names are the runtime names). setText() cannot be used there because it needs a level.
 */
final class CanvasSignText
{
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final VarHandle FRONT_TEXT;
	private static final VarHandle BACK_TEXT;

	static {
		VarHandle front = null;
		VarHandle back = null;
		try {
			MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(SignBlockEntity.class, MethodHandles.lookup());
			front = lookup.findVarHandle(SignBlockEntity.class, "frontText", SignText.class);
			back = lookup.findVarHandle(SignBlockEntity.class, "backText", SignText.class);
		} catch (ReflectiveOperationException | RuntimeException e) {
			LOGGER.warn("Farmer's Delight: could not access sign text fields; dark canvas signs will default to black text", e);
		}
		FRONT_TEXT = front;
		BACK_TEXT = back;
	}

	private CanvasSignText() {
	}

	static void setInitialColor(SignBlockEntity sign, DyeColor color, boolean front, boolean back) {
		SignText text = SignText.EMPTY.withColor(color);
		if (front && FRONT_TEXT != null) FRONT_TEXT.set(sign, text);
		if (back && BACK_TEXT != null) BACK_TEXT.set(sign, text);
	}
}
