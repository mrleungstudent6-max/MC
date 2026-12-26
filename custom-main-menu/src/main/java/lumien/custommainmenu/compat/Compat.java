package lumien.custommainmenu.compat;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.realmsclient.RealmsMainScreen;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import lumien.custommainmenu.CustomMainMenu;
import lumien.custommainmenu.gui.ConfigScreen;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
//#if mc >= 260401
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TextureProvider2d;
import net.minecraft.core.Holder;
import net.minecraft.server.packs.resources.ResourceManager;
//#else
import net.minecraft.client.renderer.texture.DynamicTexture;
//#endif
//#if mc >= 260300
import com.mojang.blaze3d.Blaze3D;
//#elif mc >= 12111
import net.minecraft.util.Util;
//#else
import net.minecraft.Util;
//#endif
//#if mc >= 12101
import net.minecraft.client.gui.screens.options.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screens.options.ChatOptionsScreen;
import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.options.SkinCustomizationScreen;
import net.minecraft.client.gui.screens.options.SoundOptionsScreen;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
//#else
import net.minecraft.client.gui.screens.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screens.ChatOptionsScreen;
import net.minecraft.client.gui.screens.LanguageSelectScreen;
import net.minecraft.client.gui.screens.OptionsScreen;
import net.minecraft.client.gui.screens.SkinCustomizationScreen;
import net.minecraft.client.gui.screens.SoundOptionsScreen;
import net.minecraft.client.gui.screens.VideoSettingsScreen;
import net.minecraft.client.gui.screens.controls.ControlsScreen;
//#endif
//#if mc >= 12001
import net.minecraft.client.gui.screens.CreditsAndAttributionScreen;
//#endif
//#if mc >= 11802
import net.minecraft.client.multiplayer.resolver.ServerAddress;
//#endif
//#if mc < 11900
import net.minecraft.network.chat.TextComponent;
//#endif

/** Everything whose name or signature depends on the Minecraft version and that is not drawing. */
public final class Compat {
	//#if mc >= 260300
	public static final int LEFT_BUTTON = com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT;
	//#else
	public static final int LEFT_BUTTON = 0;
	//#endif
	private static int textureCounter;

	private Compat() {}

	public static Component literal(String text) {
		//#if mc >= 11900
		return Component.literal(text);
		//#else
		return new TextComponent(text);
		//#endif
	}

	public static String minecraftVersion() {
		//#if mc >= 12106
		return SharedConstants.getCurrentVersion().name();
		//#else
		return SharedConstants.getCurrentVersion().getName();
		//#endif
	}

	/** 0 means automatic. */
	public static int guiScale() {
		Options options = Minecraft.getInstance().options;
		if (options == null) return 0;
		//#if mc >= 11900
		return options.guiScale().get();
		//#else
		return options.guiScale;
		//#endif
	}

	public static void setScreen(Screen screen) {
		//#if mc >= 260200
		Minecraft.getInstance().gui.setScreen(screen);
		//#else
		Minecraft.getInstance().setScreen(screen);
		//#endif
	}

	public static boolean isShiftDown() {
		//#if mc >= 12109
		return Minecraft.getInstance().hasShiftDown();
		//#else
		return Screen.hasShiftDown();
		//#endif
	}

	public static void initScreen(Screen screen, int width, int height) {
		//#if mc >= 12111
		screen.init(width, height);
		//#else
		screen.init(Minecraft.getInstance(), width, height);
		//#endif
	}

	public static boolean isVisible(AbstractButton button) {
		//#if mc >= 260401
		return button.isVisible();
		//#else
		return button.visible;
		//#endif
	}

	public static void press(AbstractButton button) {
		//#if mc >= 12109
		//#if mc >= 260401
		button.onPress(new net.minecraft.client.input.KeyEvent(0, 0, 0, false));
		//#else
		button.onPress(new net.minecraft.client.input.KeyEvent(0, 0, 0));
		//#endif
		//#else
		button.onPress();
		//#endif
	}

	public static InputStream openResource(Identifier id) throws IOException {
		//#if mc >= 11900
		return Minecraft.getInstance().getResourceManager().open(id);
		//#else
		return Minecraft.getInstance().getResourceManager().getResource(id).getInputStream();
		//#endif
	}

	public static Identifier uploadTexture(byte[] png) throws IOException {
		String name = "custommainmenu:dynamic/" + textureCounter++;
		Identifier id = Identifier.tryParse(name);
		//#if mc >= 260401
		NativeImage.read(png).close(); // fail here instead of later
		Minecraft.getInstance().getTextureManager().registerProvider(id, new TextureProvider2d() {
			@Override
			public TextureContents prepareState(ResourceManager resources, Identifier identifier) throws IOException {
				return new TextureContents(NativeImage.read(png), null);
			}
		});
		//#elif mc >= 12105
		Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> name, NativeImage.read(new ByteArrayInputStream(png))));
		//#else
		Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(NativeImage.read(new ByteArrayInputStream(png))));
		//#endif
		return id;
	}

	public static void releaseTexture(Identifier id) {
		Minecraft.getInstance().getTextureManager().release(id);
	}

	public static void playSound(String name) {
		Identifier id = Identifier.tryParse(name);
		if (id == null) return;
		//#if mc >= 12001
		SoundEvent sound = SoundEvent.createVariableRangeEvent(id);
		//#else
		SoundEvent sound = new SoundEvent(id);
		//#endif
		//#if mc >= 260401
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(Holder.direct(sound), 1, 1));
		//#else
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, 1, 1));
		//#endif
	}

	public static void openLink(Screen parent, String link) {
		URI uri;
		try {
			uri = new URI(link);
			String scheme = uri.getScheme();
			if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) throw new IllegalArgumentException("Only http and https links are allowed");
		} catch (Exception e) {
			CustomMainMenu.LOG.error("Cannot open the link {}", link, e);
			return;
		}
		setScreen(new ConfirmLinkScreen(accepted -> {
			//#if mc >= 260300
			if (accepted) Blaze3D.openUri(uri);
			//#else
			if (accepted) Util.getPlatform().openUri(uri);
			//#endif
			setScreen(parent);
			//#if mc >= 260300
		}, uri, false));
		//#else
		}, link, false));
		//#endif
	}

	public static void openFolder(File folder) {
		//#if mc >= 260300
		Blaze3D.openPath(folder.toPath());
		//#else
		Util.getPlatform().openFile(folder);
		//#endif
	}

	public static void loadWorld(Screen parent, String folder) {
		//#if mc >= 12101
		Minecraft.getInstance().createWorldOpenFlows().openWorld(folder, () -> setScreen(parent));
		//#elif mc >= 11900
		Minecraft.getInstance().createWorldOpenFlows().loadLevel(parent, folder);
		//#else
		Minecraft.getInstance().loadLevel(folder);
		//#endif
	}

	public static void connect(Screen parent, String name, String ip) {
		Minecraft minecraft = Minecraft.getInstance();
		//#if mc >= 12101
		ConnectScreen.startConnecting(parent, minecraft, ServerAddress.parseString(ip), new ServerData(name, ip, ServerData.Type.OTHER), false, null);
		//#elif mc >= 12001
		ConnectScreen.startConnecting(parent, minecraft, ServerAddress.parseString(ip), new ServerData(name, ip, false), false);
		//#elif mc >= 11802
		ConnectScreen.startConnecting(parent, minecraft, ServerAddress.parseString(ip), new ServerData(name, ip, false));
		//#else
		setScreen(new ConnectScreen(parent, minecraft, new ServerData(name, ip, false)));
		//#endif
	}

	/** The screens the "openGui" action knows, except the mod list and custom menus. */
	public static void openGui(Screen parent, String name) {
		Minecraft minecraft = Minecraft.getInstance();
		Options options = minecraft.options;
		switch (name) {
			case "singleplayer":
				setScreen(new SelectWorldScreen(parent));
				break;
			case "singleplayer.createworld":
				//#if mc >= 12109
				CreateWorldScreen.openFresh(minecraft, () -> setScreen(parent));
				//#elif mc >= 11900
				CreateWorldScreen.openFresh(minecraft, parent);
				//#elif mc >= 11802
				setScreen(CreateWorldScreen.createFresh(parent));
				//#else
				setScreen(CreateWorldScreen.create(parent));
				//#endif
				break;
			case "multiplayer":
				setScreen(new JoinMultiplayerScreen(parent));
				break;
			case "realms":
				setScreen(new RealmsMainScreen(parent));
				break;
			case "options":
				//#if mc >= 260000 && mc < 260300
				setScreen(new OptionsScreen(parent, options, false));
				//#else
				setScreen(new OptionsScreen(parent, options));
				//#endif
				break;
			case "languages":
				setScreen(new LanguageSelectScreen(parent, options, minecraft.getLanguageManager()));
				break;
			case "options.ressourcepacks": // spelling of the original mod
			case "options.resourcepacks":
				//#if mc >= 12001
				setScreen(new PackSelectionScreen(minecraft.getResourcePackRepository(), repository -> {
					options.updateResourcePacks(repository);
					setScreen(parent);
				}, minecraft.getResourcePackDirectory(), Component.translatable("resourcePack.title")));
				//#else
				setScreen(new PackSelectionScreen(parent, minecraft.getResourcePackRepository(), repository -> {
					java.util.List<String> before = new java.util.ArrayList<>(options.resourcePacks);
					options.resourcePacks.clear();
					options.incompatibleResourcePacks.clear();
					repository.getSelectedPacks().forEach(pack -> {
						if (pack.isFixedPosition()) return;
						options.resourcePacks.add(pack.getId());
						if (!pack.getCompatibility().isCompatible()) options.incompatibleResourcePacks.add(pack.getId());
					});
					options.save();
					if (!options.resourcePacks.equals(before)) minecraft.reloadResourcePacks();
				}, minecraft.getResourcePackDirectory(), literal(net.minecraft.client.resources.language.I18n.get("resourcePack.title"))));
				//#endif
				break;
			case "options.sounds":
				setScreen(new SoundOptionsScreen(parent, options));
				break;
			case "options.skinsettings":
				setScreen(new SkinCustomizationScreen(parent, options));
				break;
			case "options.video":
				//#if mc >= 12101
				setScreen(new VideoSettingsScreen(parent, minecraft, options));
				//#else
				setScreen(new VideoSettingsScreen(parent, options));
				//#endif
				break;
			case "options.controls":
				setScreen(new ControlsScreen(parent, options));
				break;
			case "options.multiplayer":
				setScreen(new ChatOptionsScreen(parent, options));
				break;
			case "options.accessibility":
				setScreen(new AccessibilityOptionsScreen(parent, options));
				break;
			case "credits":
				//#if mc >= 12001
				setScreen(new CreditsAndAttributionScreen(parent));
				//#else
				setScreen(new WinScreen(false, () -> setScreen(parent)));
				//#endif
				break;
			case "mainmenu":
				setScreen(new TitleScreen());
				break;
			case "custommainmenu.config":
				setScreen(new ConfigScreen(parent));
				break;
			default:
				CustomMainMenu.LOG.error("Unknown screen {}", name);
		}
	}
}
