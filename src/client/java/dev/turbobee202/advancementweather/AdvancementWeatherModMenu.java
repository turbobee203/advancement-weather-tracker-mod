package dev.turbobee202.advancementweather;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/** Optional Mod Menu integration. The config also remains available in JSON without Mod Menu. */
@Environment(EnvType.CLIENT)
public final class AdvancementWeatherModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return AdvancementWeatherConfigScreen::create;
    }
}
