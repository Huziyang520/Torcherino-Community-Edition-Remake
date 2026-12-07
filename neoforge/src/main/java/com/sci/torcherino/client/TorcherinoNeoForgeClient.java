/*
 * Copyright (C) 2026 Huziyang520
 * SPDX-License-Identifier: MIT
 */

package com.sci.torcherino.client;

import com.sci.torcherino.TorcherinoConfig;
import com.sci.torcherino.client.screen.TorcherinoScreen;
import com.sci.torcherino.network.TorcherinoPayloads;

import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Client entry point, only touched behind a dist check in the mod constructor.
 */
public final class TorcherinoNeoForgeClient {

    private TorcherinoNeoForgeClient() {
    }

    public static void init(ModContainer container) {
        // NeoForge's own configuration screen, shown by the config button of the mod list.
        // The same screen is what Forge Config API Port carries on Fabric.
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (IConfigScreenFactory) (modContainer, parent) -> new ConfigurationScreen(modContainer, parent));

        // Chat notice about the recipe switches, printed once per world join.
        NeoForge.EVENT_BUS.addListener(TorcherinoNeoForgeClient::onLoggingIn);
    }

    private static void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        if (TorcherinoConfig.joinNotice && event.getPlayer() != null) {
            event.getPlayer().sendSystemMessage(
                    Component.translatable("message.torcherino.join_notice"));
        }
    }

    /** Handles the server's "open the editor" packet. Runs on the client thread. */
    public static void handleOpenScreen(TorcherinoPayloads.OpenScreen payload) {
        TorcherinoScreenOpener.open(new TorcherinoScreen(
                payload.pos(), payload.titleKey(), payload.xRange(), payload.zRange(), payload.yRange(),
                payload.speed(), payload.redstoneMode(), payload.tierMultiplier(), payload.ownerDisplay(),
                payload.othersCanEdit(), payload.viewerIsOwner(), payload.ownerEnabled()));
    }
}
