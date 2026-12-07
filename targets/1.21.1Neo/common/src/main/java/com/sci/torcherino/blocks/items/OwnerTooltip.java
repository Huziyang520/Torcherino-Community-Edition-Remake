/*
 * Copyright (C) 2026 Huziyang520
 * SPDX-License-Identifier: MIT
 */

package com.sci.torcherino.blocks.items;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.List;
import java.util.UUID;

final class OwnerTooltip {

    /** The very key the editor uses for its owner line, so both always read the same. */
    private static final String OWNER_KEY = "gui.torcherino.owner";
    private OwnerTooltip() {
    }

    /**
     * Appends the owner line of the torch this item was broken from, if the stack carries one.
     */
    static void appendOwner(ItemStack stack, List<Component> tooltip) {
        // 1.20.5 moved the dropped block entity payload from the BlockEntityTag NBT element into
        // the minecraft:block_entity_data component.
        final CustomData data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (data == null) {
            return;
        }
        final CompoundTag tag = data.copyTag();
        String name = tag.contains("OwnerName") ? tag.getString("OwnerName") : "";
        if (name.isEmpty() && tag.contains("Owner")) {
            name = shorten(tag.getString("Owner"));
        }
        if (name.isEmpty()) {
            return;
        }
        tooltip.add(Component.translatable(OWNER_KEY, name).withStyle(ChatFormatting.GRAY));
    }

    /** Short form of the recorded owner: readable without guessing a name. */
    private static String shorten(String ownerId) {
        if (ownerId.isEmpty()) {
            return ownerId;
        }
        try {
            UUID.fromString(ownerId);
        } catch (IllegalArgumentException e) {
            // Not a UUID: show what is stored instead of hiding it.
            return ownerId;
        }
        return ownerId.length() <= 8 ? ownerId : ownerId.substring(0, 8);
    }
}
