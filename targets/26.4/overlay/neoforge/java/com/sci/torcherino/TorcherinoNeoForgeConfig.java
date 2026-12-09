/*
 * Copyright (C) 2026 Huziyang520
 * SPDX-License-Identifier: MIT
 */

package com.sci.torcherino;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;

/**
 * Registers the shared {@link TorcherinoConfigSpec} with NeoForge and keeps the static
 * fields in step with the tracked files.
 */
public final class TorcherinoNeoForgeConfig {

    private TorcherinoNeoForgeConfig() {
    }

    public static void register(ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, TorcherinoConfigSpec.Client.SPEC,
                TorcherinoConfig.CLIENT_FILE_NAME);
        container.registerConfig(ModConfig.Type.valueOf(TorcherinoConfigSpec.serverTypeName()), TorcherinoConfigSpec.Server.SPEC,
                TorcherinoConfig.SERVER_FILE_NAME);
        container.getEventBus().addListener(TorcherinoNeoForgeConfig::onLoading);
        container.getEventBus().addListener(TorcherinoNeoForgeConfig::onReloading);
    }

    private static void onLoading(ModConfigEvent.Loading event) {
        TorcherinoConfigSpec.apply(event.getConfig());
    }

    private static void onReloading(ModConfigEvent.Reloading event) {
        TorcherinoConfigSpec.apply(event.getConfig());
    }
}

