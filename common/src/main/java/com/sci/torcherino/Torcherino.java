/*
 * Copyright (C) 2026 Huziyang520
 * SPDX-License-Identifier: MIT
 */

package com.sci.torcherino;

import com.sci.torcherino.platform.Services;

/**
 * Common entry point. Invoked by the loader entry point once the registry window is
 * open, so that every {@code ModBlocks} field already holds a live instance.
 */
public final class Torcherino {

    private Torcherino() {
    }

    public static void init() {
        // The config values arrive through the loader's config events before this point.
        TorcherinoRegistry.registerDefaults();
        Constants.LOG.info("Torcherino {} initialised on {}",
                Services.PLATFORM.getEnvironmentName(), Services.PLATFORM.getPlatformName());
    }

    /**
     * Rebuilds the default blacklist after a configuration reload.
     */
    public static void reload() {
        TorcherinoRegistry.registerDefaults();
    }
}
