/*
 * Copyright (C) 2026 Huziyang520
 * SPDX-License-Identifier: MIT
 */

package com.sci.torcherino.platform.services;

import com.sci.torcherino.blocks.tiles.TileTorcherino;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;


/**
 * Loader agnostic access to the few platform specific primitives the common code
 * needs. Implementations live in the loader specific projects and are located
 * through {@link java.util.ServiceLoader}.
 */
public interface IPlatformHelper {

    /**
     * @return the human readable name of the loader currently running the mod.
     */
    String getPlatformName();

    /**
     * @param modId the mod id to look up.
     * @return true when a mod with that id is currently loaded.
     */
    boolean isModLoaded(String modId);

    /**
     * @return true when running inside a development environment.
     */
    boolean isDevelopmentEnvironment();

    /**
     * Sends the client side "modifier key" state to the server.
     *
     * @param pressed true when the modifier key is currently held down.
     */
    void sendModifierKeyToServer(boolean pressed);

    /**
     * Asks the client of {@code player} to open the editor. Server side only.
     */
    void openTorcherinoScreen(ServerPlayer player, TileTorcherino torcherino);

    /**
     * Sends the values edited in the graphical editor to the server. Client side only.
     */
    void sendTorcherinoValues(BlockPos pos, int xRange, int zRange, int yRange, int speed, int redstoneMode);

    /**
     * Sends an owner setting change; only the owner may send it, and the server checks again.
     */
    void sendTorcherinoOwnerSettings(BlockPos pos, boolean othersCanEdit, boolean unclaim);

    default String getEnvironmentName() {
        return this.isDevelopmentEnvironment() ? "development" : "production";
    }
}
