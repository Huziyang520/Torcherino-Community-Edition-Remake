/*
 * Copyright (C) 2026 Huziyang520
 * SPDX-License-Identifier: MIT
 */

package com.sci.torcherino.client;

import com.sci.torcherino.Constants;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

import net.neoforged.neoforge.client.gui.ConfigurationScreen;

/**
 * Hooks the configuration screen into Mod Menu; the screen itself comes from Forge Config API Port.
 */
public class TorcherinoModMenu implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> new ConfigurationScreen(Constants.MOD_ID, parent);
    }
}
