package dinged.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dinged.config.ConfigScreen;

public final class DingedModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory getModConfigScreenFactory() {
        return ConfigScreen.factory(ConfigScreenFactory.class);
    }
}
