/*
 * Copyright (C) 2026 Huziyang520
 * SPDX-License-Identifier: MIT
 */

package com.sci.torcherino.platform;

import com.sci.torcherino.blocks.tiles.TileTorcherino;
import com.sci.torcherino.network.TorcherinoFabricNetworking;
import com.sci.torcherino.network.TorcherinoPayloads;
import com.sci.torcherino.network.TorcherinoServerHandlers;
import com.sci.torcherino.platform.services.IPlatformHelper;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

/**
 * Fabric implementation of the platform service.
 */
public class FabricPlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {
        return "Fabric";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public void sendModifierKeyToServer(boolean pressed) {
        TorcherinoFabricNetworking.sendToServer(new TorcherinoPayloads.ModifierKey(pressed));
    }

    @Override
    public void openTorcherinoScreen(ServerPlayer player, TileTorcherino torcherino) {
        TorcherinoFabricNetworking.openScreen(player, TorcherinoServerHandlers.openScreenPacket(player, torcherino));
    }

    @Override
    public void sendTorcherinoValues(BlockPos pos, int xRange, int zRange, int yRange, int speed, int redstoneMode) {
        TorcherinoFabricNetworking.sendToServer(new TorcherinoPayloads.SetValues(pos, xRange, zRange, yRange, speed, redstoneMode));
    }

    @Override
    public void sendTorcherinoOwnerSettings(BlockPos pos, boolean othersCanEdit, boolean unclaim) {
        TorcherinoFabricNetworking.sendToServer(new TorcherinoPayloads.OwnerSettings(pos, othersCanEdit, unclaim));
    }
}
