//#if fabric
package lumien.custommainmenu.loader;

import lumien.custommainmenu.CustomMainMenu;
import net.fabricmc.api.ClientModInitializer;

public final class FabricEntry implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		CustomMainMenu.init();
	}
}
//#endif
