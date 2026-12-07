/*
 * Copyright (C) 2026 Huziyang520
 * SPDX-License-Identifier: MIT
 */

package com.sci.torcherino.compat.jade;

import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;

/**
 * Fabric entry point of the optional Jade integration, declared as the {@code jade}
 * entrypoint in {@code fabric.mod.json}.
 */
public class TorcherinoJadeFabricPlugin implements IWailaPlugin {

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        TorcherinoJadeProvider.register(registration);
    }
}
