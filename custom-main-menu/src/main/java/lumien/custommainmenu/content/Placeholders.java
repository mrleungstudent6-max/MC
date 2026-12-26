package lumien.custommainmenu.content;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import lumien.custommainmenu.compat.Compat;
import lumien.custommainmenu.loader.LoaderHooks;
import net.minecraft.client.Minecraft;

public final class Placeholders {
	private Placeholders() {}

	public static String replace(String text) {
		if (text.indexOf('#') < 0) return text;
		Date now = new Date();
		String loaderVersion = LoaderHooks.loaderVersion();
		String mods = Integer.toString(LoaderHooks.modCount());
		return text.replace("#date#", DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault()).format(now))
				.replace("#time#", new SimpleDateFormat("HH:mm").format(now))
				.replace("#mcversion#", Compat.minecraftVersion())
				.replace("#mcpversion#", Compat.minecraftVersion())
				.replace("#loader#", LoaderHooks.loaderName())
				.replace("#loaderversion#", loaderVersion)
				.replace("#fmlversion#", loaderVersion)
				.replace("#forgeversion#", loaderVersion)
				.replace("#modsloaded#", mods)
				.replace("#modsactive#", mods)
				.replace("#username#", Minecraft.getInstance().getUser().getName());
	}
}
