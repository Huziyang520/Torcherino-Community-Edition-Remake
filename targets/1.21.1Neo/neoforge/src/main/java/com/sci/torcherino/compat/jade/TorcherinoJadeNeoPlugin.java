/*
 * Copyright (C) 2026 Huziyang520
 * SPDX-License-Identifier: MIT
 */

package com.sci.torcherino.compat.jade;

import com.sci.torcherino.Constants;

import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/**
 * NeoForge entry point of the optional Jade integration. The annotation value is the plugin
 * id, which is also the category name Jade uses in its plugin configuration.
 */
@WailaPlugin(Constants.MOD_ID)
public class TorcherinoJadeNeoPlugin implements IWailaPlugin {

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        TorcherinoJadeProvider.register(registration);
    }
}
