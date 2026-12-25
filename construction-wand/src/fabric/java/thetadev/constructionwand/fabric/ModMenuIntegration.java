package thetadev.constructionwand.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import thetadev.constructionwand.client.ScreenConfig;

/** Only loaded by Mod Menu */
public class ModMenuIntegration implements ModMenuApi
{
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return ScreenConfig::new;
    }
}
