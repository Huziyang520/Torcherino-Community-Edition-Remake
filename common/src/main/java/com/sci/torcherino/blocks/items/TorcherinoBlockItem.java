/*
 * Copyright (C) 2026 Huziyang520
 * SPDX-License-Identifier: MIT
 */

package com.sci.torcherino.blocks.items;

import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.function.Consumer;

/**
 * Block item that shows the owner of the torch it was broken from. Only the tooltip is added;
 * placing is untouched and the owner is restored by the ordinary {@code BlockEntityTag} path.
 */
public class TorcherinoBlockItem extends BlockItem {

    public TorcherinoBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        OwnerTooltip.appendOwner(stack, tooltip);
        super.appendHoverText(stack, context, display, tooltip, flag);
    }
}
