package org.fuseleaf.minecarttrainsfork.client.extension.config;

import org.fuseleaf.minecarttrainsfork.client.config.ClientConfigManager;
import org.fuseleaf.minecarttrainsfork.client.gui.ConfigEntryScreen;
import org.fuseleaf.minecarttrainsfork.client.util.Toast;
import org.fuseleaf.minecarttrainsfork.util.Constant;

import org.jspecify.annotations.NonNull;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public class ConfigEntry implements ModMenuApi {

    @Override
    public @NonNull ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
            if (ClientConfigManager.isConfigAvailable()) {
                return new ConfigEntryScreen(parent);
            } else {
                Toast.toast(Constant.I18n.TOAST_API_NOT_FOUND_TITLE, Constant.I18n.TOAST_API_NOT_FOUND_DESC);

                return parent;
            }
        };
    }
}
