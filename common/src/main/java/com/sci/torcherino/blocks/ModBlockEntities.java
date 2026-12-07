/*
 * Torcherino: Copyright (C) Moze_Intel, sci4me, NinjaPhenix
 * Torcherino (modern versions): Copyright (C) 2022-2023 LukeGrahamLandry
 * This file: Copyright (C) 2026 Huziyang520
 *
 * Modifications by Huziyang520, 2026.
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.sci.torcherino.blocks;

import com.sci.torcherino.blocks.tiles.TileCompressedTorcherino;
import com.sci.torcherino.blocks.tiles.TileDoubleCompressedTorcherino;
import com.sci.torcherino.blocks.tiles.TileTorcherino;
import com.sci.torcherino.blocks.tiles.TileTripleCompressedTorcherino;
import com.sci.torcherino.platform.services.IRegistrationHelper;
import com.sci.torcherino.platform.services.RegistryEntry;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Block entity types. Every type lists the floor and wall block that share it plus the matching
 * Lanterino. Lazy for the same reason as {@link ModBlocks}; the loader builds the type because the
 * vanilla builder takes a package private supplier.
 */
public final class ModBlockEntities {

    public static RegistryEntry<BlockEntityType<TileTorcherino>> TORCHERINO;
    public static RegistryEntry<BlockEntityType<TileCompressedTorcherino>> COMPRESSED_TORCHERINO;
    public static RegistryEntry<BlockEntityType<TileDoubleCompressedTorcherino>> DOUBLE_COMPRESSED_TORCHERINO;
    public static RegistryEntry<BlockEntityType<TileTripleCompressedTorcherino>> TRIPLE_COMPRESSED_TORCHERINO;

    private ModBlockEntities() {
    }

    public static void register(IRegistrationHelper helper) {
        TORCHERINO = helper.registerBlockEntityType("torcherino_tile", TileTorcherino::new,
                () -> validBlocks(ModBlocks.TORCHERINO, ModBlocks.WALL_TORCHERINO, ModBlocks.LANTERINO,
                        ModBlocks.LANTERN));

        COMPRESSED_TORCHERINO = helper.registerBlockEntityType("compressed_torcherino_tile",
                TileCompressedTorcherino::new,
                () -> validBlocks(ModBlocks.COMPRESSED_TORCHERINO, ModBlocks.WALL_COMPRESSED_TORCHERINO,
                        ModBlocks.COMPRESSED_LANTERINO, ModBlocks.COMPRESSED_LANTERN));

        DOUBLE_COMPRESSED_TORCHERINO = helper.registerBlockEntityType("double_compressed_torcherino_tile",
                TileDoubleCompressedTorcherino::new,
                () -> validBlocks(ModBlocks.DOUBLE_COMPRESSED_TORCHERINO, ModBlocks.WALL_DOUBLE_COMPRESSED_TORCHERINO,
                        ModBlocks.DOUBLE_COMPRESSED_LANTERINO, ModBlocks.DOUBLE_COMPRESSED_LANTERN));

        TRIPLE_COMPRESSED_TORCHERINO = helper.registerBlockEntityType("triple_compressed_torcherino_tile",
                TileTripleCompressedTorcherino::new,
                () -> validBlocks(ModBlocks.TRIPLE_COMPRESSED_TORCHERINO, ModBlocks.WALL_TRIPLE_COMPRESSED_TORCHERINO,
                        ModBlocks.TRIPLE_COMPRESSED_LANTERINO, ModBlocks.TRIPLE_COMPRESSED_LANTERN));
    }

    @SafeVarargs
    private static Block[] validBlocks(RegistryEntry<? extends Block>... entries) {
        final Block[] blocks = new Block[entries.length];
        for (int i = 0; i < entries.length; i++) {
            blocks[i] = entries[i].get();
        }
        return blocks;
    }
}
