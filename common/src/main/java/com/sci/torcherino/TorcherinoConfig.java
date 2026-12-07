/*
 * Torcherino: Copyright (C) Moze_Intel, sci4me, NinjaPhenix
 * Torcherino (modern versions): Copyright (C) 2022-2023 LukeGrahamLandry
 * This file: Copyright (C) 2026 Huziyang520
 *
 * Derived portions stay under LGPL-3.0-only; additions and modifications are MIT.
 * See LICENSE for both texts.
 * SPDX-License-Identifier: LGPL-3.0-only AND MIT
 */

package com.sci.torcherino;

import java.util.ArrayList;
import java.util.List;

/**
 * Loader independent configuration values. {@code gui.*} is a client preference; the recipe switches
 * and the blacklist are read by the server while the data pack loads.
 */
public final class TorcherinoConfig {

    /**
     * Bumped whenever a shipped default changes. Only used to migrate an existing file once:
     * a value below this one triggers the migration in {@link TorcherinoConfigSpec#apply} and
     * is then written back, so it never runs twice.
     */
    public static final int CONFIG_VERSION = 2;

    /** The jukebox block entity restarts its song on every tick, so it is never accelerated. */
    public static final String JUKEBOX_BLOCK = "minecraft:jukebox";

    /** Client preferences. Never read by a dedicated server. */
    public static final String CLIENT_FILE_NAME = Constants.MOD_ID + "-client.toml";
    /** Server behaviour: recipe switches and the blacklist. */
    public static final String SERVER_FILE_NAME = Constants.MOD_ID + "-server.toml";

    // ---- client file -------------------------------------------------------------------

    /**
     * {@code true} (default) opens the graphical editor when a Torcherino is right
     * clicked; {@code false} restores the classic quick interaction (right click cycles
     * the area, the modifier key cycles the speed). Only one of the two is ever active.
     */
    public static boolean useGui = true;
    /**
     * {@code true} slides the editor handles continuously inside a step, {@code false}
     * (default) pulls every handle onto the nearest step while dragging.
     */
    public static boolean freeSpeedMultiplier = false;
    /**
     * {@code true} (default) prints the "recipes are controlled by the server" notice in
     * chat when a world is joined. Client side, purely informational.
     */
    public static boolean joinNotice = true;

    // ---- server file -------------------------------------------------------------------

    /** Is the cheap recipe used instead of the nether star one? */
    public static boolean overPoweredRecipe = true;
    /** Is the recipe for the Compressed Torcherino enabled? */
    public static boolean compressedTorcherino = true;
    /** Only takes effect if Compressed Torcherinos are enabled. */
    public static boolean doubleCompressedTorcherino = true;
    /** Only takes effect if Compressed and Double Compressed Torcherinos are enabled. */
    public static boolean tripleCompressedTorcherino = true;
    /**
     * Switch of the per Torcherino cap below. {@code false} (default) leaves the cap unused.
     */
    public static boolean maxAcceleratedTicksEnabled = false;
    /**
     * Cap of acceleration calls per torch per tick, only read while the switch above is on. {@code 0}
     * means unlimited. The scan rotates its starting section, so no part of the area is starved.
     */
    public static int maxAcceleratedTicksPerTick = 16384;
    /**
     * Divides the rounds while the server tick is slower than the threshold. Off plays the configured
     * speed back exactly as written.
     */
    public static boolean adaptiveThrottle = false;
    /**
     * Switch of the server wide cap below. {@code false} (default) leaves it unused, so only
     * the per Torcherino cap can apply.
     */
    public static boolean maxAcceleratedTicksGlobalEnabled = false;
    /**
     * Cap of acceleration calls for the whole mod per tick, shared over the torches that scanned in the
     * previous tick. Only read while the switch above is on; {@code 0} means unlimited.
     */
    public static int maxAcceleratedTicksPerTickGlobal = 65536;
    /** Tick duration above which the adaptive brake starts scaling down; 50 ms = TPS 20. */
    public static int adaptiveThrottleThresholdMs = 50;
    /** Upper bound of the adaptive brake divisor, so a stuck server cannot scale to zero. */
    public static int adaptiveThrottleMaxDivisor = 256;
    /**
     * Caps positions that stopped changing at one call per tick. Lowers the configured rate, so it is
     * off by default.
     */
    public static boolean skipSaturatedPositions = false;
    /**
     * One call with probability {@code rounds * randomTickSpeed / 4096} instead of {@code rounds} calls:
     * same expected rate, cost independent of the multiplier.
     */
    public static boolean probabilisticRandomTick = true;
    /**
     * Master switch. Off: nothing is claimed, everybody may edit, no owner row. Stored claims are kept
     * and simply ignored until the switch is back on.
     */
    public static boolean ownerSystem = false;
    /**
     * Owner gate: a Torcherino only accelerates while its recorded owner is online. Off by default,
     * and ignored for Torcherinos that have no owner.
     */
    public static boolean ownerOnlyWhenOnline = false;
    /** Seconds between two diagnostic log lines of the acceleration loop; 0 = silent. */
    public static int statsLogIntervalSeconds = 0;
    /**
     * Drops a broken Torcherino without its settings. Off by default: the settings travel with the
     * item, so a torch can be moved without reconfiguring it.
     */
    public static boolean clearConfigOnBreak = false;

    /**
     * @return the per Torcherino cap that is really in effect: {@code 0} while the switch is
     *         off (or the value is {@code 0}), which is what the acceleration core reads.
     */
    public static int effectiveMaxAcceleratedTicksPerTick() {
        return maxAcceleratedTicksEnabled ? Math.max(0, maxAcceleratedTicksPerTick) : 0;
    }

    /** @return the server wide cap that is really in effect; see the method above. */
    public static int effectiveMaxAcceleratedTicksGlobal() {
        return maxAcceleratedTicksGlobalEnabled ? Math.max(0, maxAcceleratedTicksPerTickGlobal) : 0;
    }


    /** Entries of the form {@code modid:unlocalized}. */
    public static List<String> blacklistedBlocks = new ArrayList<>();
    /** Fully qualified class names of BlockEntity types. */
    public static List<String> blacklistedTiles = new ArrayList<>();

    private TorcherinoConfig() {
    }

    /**
     * Reads a boolean switch by name for the recipe conditions. Unknown names answer {@code false}.
     */
    public static boolean flag(String name) {
        return switch (name) {
            case "overPoweredRecipe" -> overPoweredRecipe;
            case "compressedTorcherino" -> compressedTorcherino;
            case "doubleCompressedTorcherino" -> doubleCompressedTorcherino;
            case "tripleCompressedTorcherino" -> tripleCompressedTorcherino;
            case "useGui" -> useGui;
            case "freeSpeedMultiplier" -> freeSpeedMultiplier;
            default -> false;
        };
    }
}
