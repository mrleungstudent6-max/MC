package vectorwing.farmersdelight.common.registry;

public class RegistryAliases
{
	public static void addRegistryAliases() {
		addBlockAlias("basket", "bamboo_basket");
		addItemAlias("basket", "bamboo_basket");
	}

	public static void addBlockAlias(String oldName, String newName) {
		// TODO(port): 26.4 and Fabric API have no registry alias mechanism (NeoForge Registry#addAlias); old ids are not migrated.
	}

	public static void addItemAlias(String oldName, String newName) {
		// TODO(port): see addBlockAlias.
	}
}
