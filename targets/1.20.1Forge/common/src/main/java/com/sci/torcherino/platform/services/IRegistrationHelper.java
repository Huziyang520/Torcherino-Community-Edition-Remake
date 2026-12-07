/*
 * Copyright (C) 2026 Huziyang520
 * SPDX-License-Identifier: MIT
 */

package com.sci.torcherino.platform.services;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Supplier;

/**
 * Registry writes for the common code, which is compiled twice and cannot reference loader APIs.
 * Everything is a supplier: blocks may only be built while the loader holds the registry open
 * (eager construction throws "Registry is already frozen").
 */
public interface IRegistrationHelper {

    <T extends Block> RegistryEntry<T> registerBlock(String name, Supplier<T> supplier);

    <T extends Item> RegistryEntry<T> registerItem(String name, Supplier<T> supplier);

    <T extends BlockEntity> RegistryEntry<BlockEntityType<T>> registerBlockEntityType(
            String name, BlockEntityFactory<T> factory, Supplier<Block[]> validBlocks);
}
