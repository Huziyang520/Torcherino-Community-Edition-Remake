/*
 * Copyright (C) 2026 Huziyang520
 * SPDX-License-Identifier: MIT
 */

package com.sci.torcherino.client;

import com.sci.torcherino.TorcherinoConfig;
import com.sci.torcherino.blocks.ModBlocks;
import com.sci.torcherino.client.screen.TorcherinoScreen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Client only Forge handlers. This class must only be touched from inside a
 * {@code Dist.CLIENT} guard, since it references client only types.
 */
public final class TorcherinoForgeClientEvents {

    private TorcherinoForgeClientEvents() {
    }

    /**
     * Custom blocks default to {@code RenderType.solid()}, which paints the transparent pixels of the
     * torch textures black; vanilla registers its torches as cutout.
     */
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (Block block : ModBlocks.blocksForRendering()) {
                ItemBlockRenderTypes.setRenderLayer(block, RenderType.cutout());
            }
        });
    }

    /**
     * Client side half of the editor: the server asked for it, so open it. Only reachable
     * on the physical client, which is why this class is never touched on a server.
     */
    public static void openScreen(BlockPos pos, String titleKey, int xRange, int zRange, int yRange, int speed,
                                  int redstoneMode, int tierMultiplier, String ownerDisplay, boolean othersCanEdit,
                                  boolean viewerIsOwner, boolean ownerEnabled) {
        Minecraft.getInstance().setScreen(new TorcherinoScreen(pos, titleKey, xRange, zRange, yRange, speed,
                redstoneMode, tierMultiplier, ownerDisplay, othersCanEdit, viewerIsOwner, ownerEnabled));
    }

    /**
     * Prints the recipe notice in chat after joining a world, unless the player turned it
     * off in the client configuration.
     */
    public static void onLoggedIn(net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingIn event) {
        if (!TorcherinoConfig.joinNotice) {
            return;
        }
        event.getPlayer().displayClientMessage(Component.translatable("message.torcherino.join_notice"), false);
    }
}
