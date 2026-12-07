/*
 * Torcherino: Copyright (C) Moze_Intel, sci4me, NinjaPhenix
 * Torcherino (modern versions): Copyright (C) 2022-2023 LukeGrahamLandry
 * This file: Copyright (C) 2026 Huziyang520
 *
 * Modifications by Huziyang520, 2026.
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.sci.torcherino.blocks.blocks;

import com.sci.torcherino.TorcherinoConfig;
import com.sci.torcherino.blocks.tiles.TileTorcherino;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.List;

/**
 * Small shared helpers for the Torcherino block family. Lives in the same package as
 * every block class so it can stay package private.
 */
final class TorcherinoSupport {

    private TorcherinoSupport() {
    }

    /**
     * Re-reads the redstone state of the Torcherino at {@code pos}. Called from the
     * block's place and neighbour-changed hooks, so the state is correct no matter which
     * of them fires first.
     */
    static void refreshPoweredState(Level level, BlockPos pos) {
        if (level.isClientSide()) {
            return;
        }
        if (level.getBlockEntity(pos) instanceof TileTorcherino torcherino) {
            torcherino.setPoweredByRedstone(level.hasNeighborSignal(pos));
        }
    }

    /**
     * Records the placer; only the UUID and the display name are kept, never the player. An existing
     * claim wins: the dropped item carries the block entity data, which is applied before this runs.
     */
    static void recordOwner(Level level, BlockPos pos, LivingEntity placer) {
        if (level.isClientSide() || placer == null) {
            return;
        }
        if (!TorcherinoConfig.ownerSystem) {
            // Owner system switched off: nothing is claimed, so nothing has to be ignored
            // later on. Old claims stay in the world and come back when the switch is on again.
            return;
        }
        if (level.getBlockEntity(pos) instanceof TileTorcherino torcherino && torcherino.getOwnerId() == null) {
            torcherino.setOwner(placer.getUUID(), placer.getName().getString());
        }
    }

    /**
     * Keeps the settings of a broken Torcherino, but nothing else: the loot table copies the whole
     * block entity tag, whose position and redstone state made every drop a unique item.
     */
    static void stampDrops(LootParams.Builder params, List<ItemStack> drops) {
        if (!(params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof TileTorcherino torcherino)) {
            return;
        }
        final boolean keepSettings = !TorcherinoConfig.clearConfigOnBreak && torcherino.hasStoredSettings();
        for (ItemStack stack : drops) {
            stack.remove(DataComponents.BLOCK_ENTITY_DATA);
            if (keepSettings) {
                stack.set(DataComponents.BLOCK_ENTITY_DATA,
                        TypedEntityData.of(torcherino.getType(), torcherino.saveSettings()));
            }
        }
    }

    /**
     * @return the server side ticker for Torcherino block entities, or {@code null} on
     *         the client so the acceleration loop never runs there.
     */
    static <T extends BlockEntity> BlockEntityTicker<T> serverTicker(Level level) {
        if (level.isClientSide()) {
            return null;
        }
        return (tickLevel, pos, state, blockEntity) -> {
            if (blockEntity instanceof TileTorcherino torcherino) {
                torcherino.tick(tickLevel, pos);
            }
        };
    }
}
