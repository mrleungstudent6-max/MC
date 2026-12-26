package thetadev.constructionwand.config;

/** Per player settings: keys and previews. */
public final class ConfigClient
{
    public static final Config CONFIG = new Config("constructionwand-client.json");

    public static final Config.BoolEntry SHOW_PREVIEW = CONFIG.bool("display.BlockPreview", true,
            "Show an outline of the blocks that are going to be placed/destroyed");
    public static final Config.BoolEntry SHOW_UNDO_PREVIEW = CONFIG.bool("display.UndoPreview", true,
            "Show a green outline of the blocks that can be undone");

    public static final Config.KeyEntry OPT_KEY = CONFIG.key("keys.OptKey", "key.keyboard.left.control",
            "Wand option key (OPTKEY)");
    public static final Config.BoolEntry SHIFTOPT_MODE = CONFIG.bool("keys.ShiftOpt", false,
            "Press SNEAK+OPTKEY instead of SNEAK for changing wand core/direction lock");
    public static final Config.BoolEntry SHIFTOPT_GUI = CONFIG.bool("keys.ShiftOptGUI", true,
            "Press SNEAK+OPTKEY instead of SNEAK for opening wand GUI");

    private ConfigClient() {
    }
}
