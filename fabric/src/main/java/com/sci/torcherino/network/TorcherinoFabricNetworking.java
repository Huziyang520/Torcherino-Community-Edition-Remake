/*
 * Copyright (C) 2026 Huziyang520
 * SPDX-License-Identifier: MIT
 */

package com.sci.torcherino.network;

import com.sci.torcherino.network.TorcherinoPayloads;
import com.sci.torcherino.network.TorcherinoServerHandlers;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/**
 * Fabric packet registration.
 */
public final class TorcherinoFabricNetworking {

    private static boolean registered;

    private TorcherinoFabricNetworking() {
    }

    /** Common side: registers the C2S types and the server side receivers. */
    public static void registerServerReceivers() {
        if (registered) {
            return;
        }
        registered = true;

        PayloadTypeRegistry.serverboundPlay().register(TorcherinoPayloads.ModifierKey.TYPE, TorcherinoPayloads.ModifierKey.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(TorcherinoPayloads.SetValues.TYPE, TorcherinoPayloads.SetValues.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(TorcherinoPayloads.OwnerSettings.TYPE, TorcherinoPayloads.OwnerSettings.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(TorcherinoPayloads.OpenScreen.TYPE, TorcherinoPayloads.OpenScreen.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(TorcherinoPayloads.ModifierKey.TYPE,
                (payload, context) -> context.server().execute(
                        () -> TorcherinoServerHandlers.handleModifierKey(context.player(), payload.pressed())));
        ServerPlayNetworking.registerGlobalReceiver(TorcherinoPayloads.SetValues.TYPE,
                (payload, context) -> context.server().execute(
                        () -> TorcherinoServerHandlers.handleSetValues(context.player(), payload)));
        ServerPlayNetworking.registerGlobalReceiver(TorcherinoPayloads.OwnerSettings.TYPE,
                (payload, context) -> context.server().execute(
                        () -> TorcherinoServerHandlers.handleOwnerSettings(context.player(), payload)));
    }

    /** Server side: asks one client to open the editor. */
    public static void openScreen(ServerPlayer player, TorcherinoPayloads.OpenScreen payload) {
        ServerPlayNetworking.send(player, payload);
    }

    /** Client side: sends one packet to the server. */
    public static void sendToServer(CustomPacketPayload payload) {
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(payload);
    }
}
