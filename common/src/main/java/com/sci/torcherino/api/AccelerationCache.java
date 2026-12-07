/*
 * Copyright (C) 2026 Huziyang520
 * SPDX-License-Identifier: MIT
 */

package com.sci.torcherino.api;

import com.sci.torcherino.TorcherinoRegistry;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Per state lookup of the acceleration attributes. States are immutable and the only mutable input is
 * the blacklist, which invalidates the cache when rebuilt. Concurrent because a config reload may
 * rebuild the blacklist on another thread.
 */
public final class AccelerationCache {

    /** The state may be handed extra random ticks. */
    public static final int RANDOM_TICK = 1;
    /** The state owns a block entity that may be handed extra ticks. */
    public static final int BLOCK_ENTITY = 2;
    /** The state is worth visiting at all: not air, not a fluid, not blacklisted, and one of the two above. */
    public static final int ACCELERATABLE = 4;

    /** {@code 0} means "nothing to do here"; the boxed small integers are shared by the JDK. */
    private static final Map<BlockState, Integer> FLAGS = new ConcurrentHashMap<>(4096);

    private AccelerationCache() {
    }

    /**
     * @param state an immutable block state.
     * @return the OR of {@link #RANDOM_TICK}, {@link #BLOCK_ENTITY} and {@link #ACCELERATABLE},
     *         or {@code 0} when the state can never produce work.
     */
    public static int flags(BlockState state) {
        final Integer cached = FLAGS.get(state);
        if (cached != null) {
            return cached;
        }
        final int computed = compute(state);
        FLAGS.put(state, computed);
        return computed;
    }

    /** @return {@code true} when a section holding this state has to be walked. */
    public static boolean isAcceleratable(BlockState state) {
        return (flags(state) & ACCELERATABLE) != 0;
    }

    /** Drops every cached answer. Called whenever the blacklist is rebuilt. */
    public static void invalidate() {
        FLAGS.clear();
    }

    private static int compute(BlockState state) {
        if (state.isAir()) {
            return 0;
        }
        final boolean randomTick = state.isRandomlyTicking();
        final boolean blockEntity = state.hasBlockEntity();
        if (!randomTick && !blockEntity) {
            return 0;
        }
        final Block block = state.getBlock();
        if (block instanceof LiquidBlock || TorcherinoRegistry.isBlockBlacklisted(block)) {
            return 0;
        }
        int flags = ACCELERATABLE;
        if (randomTick) {
            flags |= RANDOM_TICK;
        }
        if (blockEntity) {
            flags |= BLOCK_ENTITY;
        }
        return flags;
    }
}
