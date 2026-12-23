package gtnhqol.mishmash.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import gtnhqol.mishmash.client.ConfigScreen;

/** The config button in Mod Menu's list, when Mod Menu is installed. */
public final class ModMenuEntry implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return ConfigScreen::new;
    }
}
