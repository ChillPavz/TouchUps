package com.chillpavz.touchups;

import com.chillpavz.touchups.config.TouchUpsConfigScreen;
import com.chillpavz.touchups.platform.Services;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.gui.screens.Screen;

/**
 * Mod Menu's Config button. Only Mod Menu loads this class, and the screen needs Cloth, so with
 * either missing there is simply no button and config/touchups.json still works.
 */
public final class TouchUpsModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        if (!Services.PLATFORM.isModLoaded("cloth-config")) {
            return parent -> null;
        }
        ConfigScreenFactory<Screen> factory = TouchUpsConfigScreen::create;
        return factory;
    }
}
