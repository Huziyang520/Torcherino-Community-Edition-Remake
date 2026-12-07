/*
 * Torcherino: Copyright (C) Moze_Intel, sci4me, NinjaPhenix
 * Torcherino (modern versions): Copyright (C) 2022-2023 LukeGrahamLandry
 * This file: Copyright (C) 2026 Huziyang520
 *
 * Modifications by Huziyang520, 2026.
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.sci.torcherino.blocks.blocks;

import com.sci.torcherino.blocks.tiles.TileTorcherino;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.redstone.Orientation;

import java.util.List;

/**
 * Floor standing torch. Minecraft splits floor and wall torches, so the wall variant is
 * {@link BlockWallTorcherino} and the item is a {@code StandingAndWallBlockItem}.
 */
public class BlockTorcherino extends TorchBlock implements EntityBlock {

    public BlockTorcherino(BlockBehaviour.Properties properties) {
        super(ParticleTypes.FLAME, properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileTorcherino(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        TorcherinoSupport.recordOwner(level, pos, placer);
        super.setPlacedBy(level, pos, state, placer, stack);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return TorcherinoSupport.serverTicker(level);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        final List<ItemStack> drops = super.getDrops(state, params);
        TorcherinoSupport.stampDrops(params, drops);
        return drops;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        TorcherinoSupport.refreshPoweredState(level, pos);
        super.onPlace(state, level, pos, oldState, isMoving);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, Orientation orientation, boolean isMoving) {
        TorcherinoSupport.refreshPoweredState(level, pos);
        super.neighborChanged(state, level, pos, block, orientation, isMoving);
    }
}
