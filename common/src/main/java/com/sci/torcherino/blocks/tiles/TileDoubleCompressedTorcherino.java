/*
 * Torcherino: Copyright (C) Moze_Intel, sci4me, NinjaPhenix
 * Torcherino (modern versions): Copyright (C) 2022-2023 LukeGrahamLandry
 * This file: Copyright (C) 2026 Huziyang520
 *
 * Modifications by Huziyang520, 2026.
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.sci.torcherino.blocks.tiles;

import com.sci.torcherino.blocks.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Compression tier 2 - eighty-one times the base speed. */
public class TileDoubleCompressedTorcherino extends TileTorcherino {

    public TileDoubleCompressedTorcherino(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DOUBLE_COMPRESSED_TORCHERINO.get(), pos, state);
    }

    @Override
    protected int speed(int base) {
        return base * 81;
    }
}
