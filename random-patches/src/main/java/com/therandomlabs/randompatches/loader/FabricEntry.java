//#if fabric
package com.therandomlabs.randompatches.loader;

import com.therandomlabs.randompatches.RandomPatches;
import net.fabricmc.api.ModInitializer;

public final class FabricEntry implements ModInitializer {
	@Override
	public void onInitialize() {
		RandomPatches.init();
	}
}
//#endif
