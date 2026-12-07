/*
 * Copyright (C) 2026 Huziyang520
 * SPDX-License-Identifier: MIT
 */

package com.sci.torcherino.blocks.items;

import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.List;

/**
 * Wall aware torch item that shows the owner of the torch it was broken from. Only the tooltip is
 * added; the owner is restored by the ordinary {@code BlockEntityTag} path.
 */
public class TorcherinoStandingAndWallBlockItem extends StandingAndWallBlockItem {

    public TorcherinoStandingAndWallBlockItem(Block standingBlock, Block wallBlock, Properties properties,
                                              Direction attachmentDirection) {
        super(standingBlock, wallBlock, properties, attachmentDirection);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        OwnerTooltip.appendOwner(stack, level, tooltip);
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
