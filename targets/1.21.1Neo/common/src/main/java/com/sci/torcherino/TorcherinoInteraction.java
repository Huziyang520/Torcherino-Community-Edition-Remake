/*
 * Torcherino: Copyright (C) Moze_Intel, sci4me, NinjaPhenix
 * Torcherino (modern versions): Copyright (C) 2022-2023 LukeGrahamLandry
 * This file: Copyright (C) 2026 Huziyang520
 *
 * Derived portions stay under LGPL-3.0-only; additions and modifications are MIT.
 * See LICENSE for both texts.
 * SPDX-License-Identifier: LGPL-3.0-only AND MIT
 */

package com.sci.torcherino;

import com.mojang.authlib.GameProfile;
import com.sci.torcherino.blocks.tiles.TileTorcherino;
import com.sci.torcherino.platform.Services;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Optional;
import java.util.UUID;

/**
 * Right-click behaviour shared by every Torcherino block: open the editor, or with
 * {@code general.useGui} off fall back to the quick interaction (area cycles, modifier cycles speed).
 */
public final class TorcherinoInteraction {

    private TorcherinoInteraction() {
    }

    /**
     * Owner name for display: online name, cached name, short UUID, or empty when unclaimed.
     */
    public static String ownerDisplay(ServerPlayer viewer, TileTorcherino torcherino) {
        final String owner = torcherino.getOwnerId();
        if (owner == null || owner.isEmpty()) {
            return "";
        }
        final UUID uuid;
        try {
            uuid = UUID.fromString(owner);
        } catch (IllegalArgumentException e) {
            // Unreadable owner: show what is stored instead of hiding it.
            return owner;
        }
        final ServerPlayer online = viewer.server.getPlayerList().getPlayer(uuid);
        if (online != null) {
            return online.getGameProfile().getName();
        }
        if (viewer.server.getProfileCache() != null) {
            final Optional<GameProfile> cached = viewer.server.getProfileCache().get(uuid);
            if (cached.isPresent()) {
                return cached.get().getName();
            }
        }
        return owner.length() <= 8 ? owner : owner.substring(0, 8);
    }

    /**
     * @return true when the interaction was consumed and the loader event must be cancelled.
     */
    public static boolean useBlock(Level level, BlockPos pos, Player player, InteractionHand hand) {
        if (hand == InteractionHand.OFF_HAND) {
            return false;
        }

        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof TileTorcherino torcherino)) {
            return false;
        }

        if (TorcherinoConfig.useGui) {
            // Sneaking keeps the vanilla interaction: the editor is deliberately not opened
            // so a player can still place blocks against the torch without a screen popping
            // up. The server side sees the same sneak state, so both sides agree.
            if (player.isShiftKeyDown()) {
                return false;
            }
            // The editor itself lives on the client, so nothing is changed here; the server
            // merely asks the client to open it.
            if (player instanceof ServerPlayer serverPlayer) {
                Services.PLATFORM.openTorcherinoScreen(serverPlayer, torcherino);
            }
            return true;
        }

        if (!level.isClientSide()) {
            // A claimed Torcherino with "other players may not edit" rejects the quick
            // interaction just like it rejects the editor values.
            if (!torcherino.mayEdit(player)) {
                if (player instanceof ServerPlayer serverPlayer) {
                    serverPlayer.displayClientMessage(
                            Component.translatable("message.torcherino.locked"), true);
                }
                return true;
            }
            // Sneaking is the modifier, exactly like the original mod: right click cycles the
            // area, sneak + right click cycles the speed. No key is registered for this, so
            // nothing can conflict with vanilla sneak.
            torcherino.changeMode(player.isShiftKeyDown());
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.displayClientMessage(torcherino.getDescription(), true);
            }
        }

        return true;
    }
}
