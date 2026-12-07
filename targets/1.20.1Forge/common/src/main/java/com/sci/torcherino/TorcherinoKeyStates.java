/*
 * Torcherino: Copyright (C) Moze_Intel, sci4me, NinjaPhenix
 * Torcherino (modern versions): Copyright (C) 2022-2023 LukeGrahamLandry
 * This file: Copyright (C) 2026 Huziyang520
 *
 * Modifications by Huziyang520, 2026.
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.sci.torcherino;

import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Server side record of the client's modifier key state, keyed by player UUID and cleared on
 * disconnect so a long running server keeps no stale entries.
 */
public final class TorcherinoKeyStates {

    private static final Map<UUID, Boolean> STATES = new HashMap<>();

    private TorcherinoKeyStates() {
    }

    public static void set(Player player, boolean pressed) {
        STATES.put(player.getUUID(), pressed);
    }

    /**
     * @return the last known state, or {@code null} when the client never reported one.
     */
    public static Boolean get(Player player) {
        return STATES.get(player.getUUID());
    }

    public static void clear(Player player) {
        STATES.remove(player.getUUID());
    }
}
