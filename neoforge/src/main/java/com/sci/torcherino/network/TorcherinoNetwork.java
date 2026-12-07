/*
 * Copyright (C) 2026 Huziyang520
 * SPDX-License-Identifier: MIT
 */

package com.sci.torcherino.network;

import com.sci.torcherino.Constants;
import com.sci.torcherino.client.TorcherinoNeoForgeClient;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/**
 * Packet registration. The payload records live in the common project; this only registers and routes
 * the types.
 */
public final class TorcherinoNetwork {

    /** Protocol version string: bump it whenever a payload layout changes. */
    private static final String PROTOCOL_VERSION = "1";

    private TorcherinoNetwork() {
    }

    public static void register(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION)
                .optional();

        registrar.playToServer(TorcherinoPayloads.ModifierKey.TYPE, TorcherinoPayloads.ModifierKey.CODEC,
                (payload, context) -> context.enqueueWork(
                        () -> TorcherinoServerHandlers.handleModifierKey((ServerPlayer) context.player(), payload.pressed())));

        registrar.playToServer(TorcherinoPayloads.SetValues.TYPE, TorcherinoPayloads.SetValues.CODEC,
                (payload, context) -> context.enqueueWork(
                        () -> TorcherinoServerHandlers.handleSetValues((ServerPlayer) context.player(), payload)));

        registrar.playToServer(TorcherinoPayloads.OwnerSettings.TYPE, TorcherinoPayloads.OwnerSettings.CODEC,
                (payload, context) -> context.enqueueWork(
                        () -> TorcherinoServerHandlers.handleOwnerSettings((ServerPlayer) context.player(), payload)));

        registrar.playToClient(TorcherinoPayloads.OpenScreen.TYPE, TorcherinoPayloads.OpenScreen.CODEC,
                (payload, context) -> context.enqueueWork(
                        () -> TorcherinoNeoForgeClient.handleOpenScreen(payload)));
    }

    /** Server side: send one packet to one player. */
    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    /** Client side: send one packet to the server. */
    public static void sendToServer(CustomPacketPayload payload) {
        ClientPacketDistributor.sendToServer(payload);
    }

    /** Kept for diagnostics: the mod id doubles as the channel namespace. */
    public static String channelName() {
        return Constants.MOD_ID;
    }
}
