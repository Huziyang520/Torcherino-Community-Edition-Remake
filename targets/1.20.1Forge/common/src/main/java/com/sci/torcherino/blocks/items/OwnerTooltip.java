/*
 * Copyright (C) 2026 Huziyang520
 * SPDX-License-Identifier: MIT
 */

package com.sci.torcherino.blocks.items;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.UUID;

final class OwnerTooltip {

    /** The very key the editor uses for its owner line, so both always read the same. */
    private static final String OWNER_KEY = "gui.torcherino.owner";
    /** Key the block entity writes its data under inside the item. */
    private static final String BLOCK_ENTITY_KEY = "BlockEntityTag";

    private OwnerTooltip() {
    }

    /**
     * Appends the owner line of the torch this item was broken from, if the stack carries one.
     */
    static void appendOwner(ItemStack stack, Level level, List<Component> tooltip) {
        final CompoundTag data = stack.getTagElement(BLOCK_ENTITY_KEY);
        if (data == null) {
            return;
        }
        String name = data.contains("OwnerName") ? data.getString("OwnerName") : "";
        if (name.isEmpty() && data.contains("Owner")) {
            name = resolveName(data.getString("Owner"), level);
        }
        if (name.isEmpty()) {
            return;
        }
        tooltip.add(Component.translatable(OWNER_KEY, name).withStyle(ChatFormatting.GRAY));
    }

    /** Name of the recorded owner: the present player, or a short form of the UUID. */
    private static String resolveName(String ownerId, Level level) {
        if (ownerId.isEmpty()) {
            return ownerId;
        }
        final UUID uuid;
        try {
            uuid = UUID.fromString(ownerId);
        } catch (IllegalArgumentException e) {
            // Not a UUID: show what is stored instead of hiding it.
            return ownerId;
        }
        if (level != null) {
            final Player player = level.getPlayerByUUID(uuid);
            if (player != null) {
                return player.getName().getString();
            }
        }
        // Offline and unknown: a short form keeps the line readable without guessing a name.
        return ownerId.length() <= 8 ? ownerId : ownerId.substring(0, 8);
    }
}
