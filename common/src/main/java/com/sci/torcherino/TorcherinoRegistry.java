/*
 * Torcherino: Copyright (C) Moze_Intel, sci4me, NinjaPhenix
 * Torcherino (modern versions): Copyright (C) 2022-2023 LukeGrahamLandry
 * This file: Copyright (C) 2026 Huziyang520
 *
 * Modifications by Huziyang520, 2026.
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.sci.torcherino;

import com.sci.torcherino.api.AccelerationCache;
import com.sci.torcherino.blocks.ModBlocks;
import com.sci.torcherino.blocks.tiles.TileCompressedTorcherino;
import com.sci.torcherino.blocks.tiles.TileDoubleCompressedTorcherino;
import com.sci.torcherino.blocks.tiles.TileTorcherino;
import com.sci.torcherino.blocks.tiles.TileTripleCompressedTorcherino;
import com.sci.torcherino.platform.Services;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.HashSet;
import java.util.Set;

/**
 * Runtime blacklist of the acceleration core. An entry with a colon is {@code modid:block}; without
 * one it is a fully qualified block entity class name.
 */
public final class TorcherinoRegistry {

    private static final Set<Block> BLACKLISTED_BLOCKS = new HashSet<>();
    private static final Set<Class<? extends BlockEntity>> BLACKLISTED_TILES = new HashSet<>();

    private TorcherinoRegistry() {
    }

    /**
     * Resolves a configuration string and blacklists whatever it points at.
     *
     * @param string either {@code modid:unlocalized} or a BlockEntity class name.
     */
    public static void blacklistString(String string) {
        if (string == null || string.isBlank()) {
            return;
        }
        final String trimmed = string.trim();
        if (trimmed.indexOf(':') == -1) {
            try {
                final Class<?> clazz = Class.forName(trimmed);
                if (!BlockEntity.class.isAssignableFrom(clazz)) {
                    Constants.LOG.info("Class not a BlockEntity: {}", trimmed);
                    return;
                }
                @SuppressWarnings("unchecked")
                final Class<? extends BlockEntity> tileClass = (Class<? extends BlockEntity>) clazz;
                blacklistTile(tileClass);
            } catch (ClassNotFoundException e) {
                Constants.LOG.info("Class not found: {}, ignoring", trimmed);
            }
            return;
        }

        final String[] parts = trimmed.split(":", 2);
        final Identifier id = Identifier.tryParse(parts[0] + ":" + parts[1]);
        if (id == null || !BuiltInRegistries.BLOCK.containsKey(id)) {
            Constants.LOG.info("Could not find block: {}, ignoring", trimmed);
            return;
        }
        final Block block = BuiltInRegistries.BLOCK.get(id).map(net.minecraft.core.Holder::value).orElse(null);
        Constants.LOG.info("Blacklisting block: {}", id);
        blacklistBlock(block);
    }

    public static void blacklistBlock(Block block) {
        // Registry entries resolve lazily, so an entry that is not registered yet yields
        // null. Skipping it is harmless: nothing can match null in the acceleration loop.
        if (block != null) {
            BLACKLISTED_BLOCKS.add(block);
        }
    }

    public static void blacklistTile(Class<? extends BlockEntity> tile) {
        BLACKLISTED_TILES.add(tile);
    }

    public static boolean isBlockBlacklisted(Block block) {
        return BLACKLISTED_BLOCKS.contains(block);
    }

    public static boolean isTileBlacklisted(Class<? extends BlockEntity> tile) {
        return BLACKLISTED_TILES.contains(tile);
    }

    /**
     * Rebuilds the default blacklist. Called once during common initialisation; safe
     * to call again after a configuration reload.
     */
    public static void registerDefaults() {
        BLACKLISTED_BLOCKS.clear();
        BLACKLISTED_TILES.clear();
        // The acceleration core caches "can this state be accelerated", which depends on the
        // blacklist that is about to be rebuilt.
        AccelerationCache.invalidate();

        // Air and fluids are never worth accelerating; each fluid is a single block here.
        blacklistBlock(Blocks.AIR);
        blacklistBlock(Blocks.WATER);
        blacklistBlock(Blocks.LAVA);

        // Own blocks, so Torcherinos never accelerate each other.
        blacklistBlock(ModBlocks.TORCHERINO.get());
        blacklistBlock(ModBlocks.WALL_TORCHERINO.get());
        blacklistBlock(ModBlocks.COMPRESSED_TORCHERINO.get());
        blacklistBlock(ModBlocks.WALL_COMPRESSED_TORCHERINO.get());
        blacklistBlock(ModBlocks.DOUBLE_COMPRESSED_TORCHERINO.get());
        blacklistBlock(ModBlocks.WALL_DOUBLE_COMPRESSED_TORCHERINO.get());
        blacklistBlock(ModBlocks.TRIPLE_COMPRESSED_TORCHERINO.get());
        blacklistBlock(ModBlocks.WALL_TRIPLE_COMPRESSED_TORCHERINO.get());
        blacklistBlock(ModBlocks.LANTERINO.get());
        blacklistBlock(ModBlocks.COMPRESSED_LANTERINO.get());
        blacklistBlock(ModBlocks.DOUBLE_COMPRESSED_LANTERINO.get());
        blacklistBlock(ModBlocks.TRIPLE_COMPRESSED_LANTERINO.get());
        blacklistBlock(ModBlocks.LANTERN.get());
        blacklistBlock(ModBlocks.COMPRESSED_LANTERN.get());
        blacklistBlock(ModBlocks.DOUBLE_COMPRESSED_LANTERN.get());
        blacklistBlock(ModBlocks.TRIPLE_COMPRESSED_LANTERN.get());

        blacklistTile(TileTorcherino.class);
        blacklistTile(TileCompressedTorcherino.class);
        blacklistTile(TileDoubleCompressedTorcherino.class);
        blacklistTile(TileTripleCompressedTorcherino.class);

        if (Services.PLATFORM.isModLoaded("projecte")) {
            blacklistString("projecte:dm_pedestal");
        }

        for (String block : TorcherinoConfig.blacklistedBlocks) {
            blacklistString(block);
        }
        for (String tile : TorcherinoConfig.blacklistedTiles) {
            blacklistString(tile);
        }
    }
}
