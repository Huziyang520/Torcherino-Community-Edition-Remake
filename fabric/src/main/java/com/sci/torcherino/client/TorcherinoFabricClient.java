/*
 * Copyright (C) 2026 Huziyang520
 * SPDX-License-Identifier: MIT
 */

package com.sci.torcherino.client;

import com.sci.torcherino.TorcherinoConfig;
import com.sci.torcherino.client.screen.TorcherinoScreen;
import com.sci.torcherino.network.TorcherinoPayloads;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.chat.Component;

/**
 * Client entry point: the editor screen and the join notice.
 */
public class TorcherinoFabricClient implements ClientModInitializer {

    /** Set on join, printed on the first tick where the local player exists. */
    private static boolean pendingJoinNotice;

    @Override
    public void onInitializeClient() {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> pendingJoinNotice = true);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!pendingJoinNotice || client.player == null) {
                return;
            }
            pendingJoinNotice = false;
            if (TorcherinoConfig.joinNotice) {
                client.player.sendSystemMessage(Component.translatable("message.torcherino.join_notice"));
            }
        });

        ClientPlayNetworking.registerGlobalReceiver(TorcherinoPayloads.OpenScreen.TYPE,
                (payload, context) -> context.client().execute(() -> open(payload)));
    }

    private static void open(TorcherinoPayloads.OpenScreen payload) {
        TorcherinoScreenOpener.open(new TorcherinoScreen(
                payload.pos(), payload.titleKey(), payload.xRange(), payload.zRange(), payload.yRange(),
                payload.speed(), payload.redstoneMode(), payload.tierMultiplier(), payload.ownerDisplay(),
                payload.othersCanEdit(), payload.viewerIsOwner(), payload.ownerEnabled()));
    }
}
