/*
 * Torcherino: Copyright (C) Moze_Intel, sci4me, NinjaPhenix
 * Torcherino (modern versions): Copyright (C) 2022-2023 LukeGrahamLandry
 * This file: Copyright (C) 2026 Huziyang520
 *
 * Modifications by Huziyang520, 2026.
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.sci.torcherino.blocks;

import com.sci.torcherino.blocks.blocks.BlockCompressedLantern;
import com.sci.torcherino.blocks.blocks.BlockCompressedLanterino;
import com.sci.torcherino.blocks.blocks.BlockCompressedTorcherino;
import com.sci.torcherino.blocks.blocks.BlockDoubleCompressedLantern;
import com.sci.torcherino.blocks.blocks.BlockDoubleCompressedLanterino;
import com.sci.torcherino.blocks.blocks.BlockDoubleCompressedTorcherino;
import com.sci.torcherino.blocks.blocks.BlockLantern;
import com.sci.torcherino.blocks.blocks.BlockLanterino;
import com.sci.torcherino.blocks.blocks.BlockTorcherino;
import com.sci.torcherino.blocks.blocks.BlockTripleCompressedLantern;
import com.sci.torcherino.blocks.blocks.BlockTripleCompressedLanterino;
import com.sci.torcherino.blocks.blocks.BlockTripleCompressedTorcherino;
import com.sci.torcherino.blocks.blocks.BlockWallCompressedTorcherino;
import com.sci.torcherino.blocks.blocks.BlockWallDoubleCompressedTorcherino;
import com.sci.torcherino.blocks.blocks.BlockWallTorcherino;
import com.sci.torcherino.blocks.blocks.BlockWallTripleCompressedTorcherino;
import com.sci.torcherino.blocks.items.TorcherinoBlockItem;
import com.sci.torcherino.blocks.items.TorcherinoStandingAndWallBlockItem;
import com.sci.torcherino.platform.services.IRegistrationHelper;
import com.sci.torcherino.platform.services.RegistryEntry;

import com.sci.torcherino.Constants;

import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/**
 * Blocks and block items of the mod. Instances are built inside the loader's supplier because
 * {@code Block}'s constructor touches {@code BuiltInRegistries}, which throws "frozen" when the
 * registry is closed.
 */
public final class ModBlocks {

    public static RegistryEntry<BlockTorcherino> TORCHERINO;
    public static RegistryEntry<BlockWallTorcherino> WALL_TORCHERINO;
    public static RegistryEntry<BlockCompressedTorcherino> COMPRESSED_TORCHERINO;
    public static RegistryEntry<BlockWallCompressedTorcherino> WALL_COMPRESSED_TORCHERINO;
    public static RegistryEntry<BlockDoubleCompressedTorcherino> DOUBLE_COMPRESSED_TORCHERINO;
    public static RegistryEntry<BlockWallDoubleCompressedTorcherino> WALL_DOUBLE_COMPRESSED_TORCHERINO;
    public static RegistryEntry<BlockTripleCompressedTorcherino> TRIPLE_COMPRESSED_TORCHERINO;
    public static RegistryEntry<BlockWallTripleCompressedTorcherino> WALL_TRIPLE_COMPRESSED_TORCHERINO;
    public static RegistryEntry<BlockLanterino> LANTERINO;
    public static RegistryEntry<BlockCompressedLanterino> COMPRESSED_LANTERINO;
    public static RegistryEntry<BlockDoubleCompressedLanterino> DOUBLE_COMPRESSED_LANTERINO;
    public static RegistryEntry<BlockTripleCompressedLanterino> TRIPLE_COMPRESSED_LANTERINO;
    public static RegistryEntry<BlockLantern> LANTERN;
    public static RegistryEntry<BlockCompressedLantern> COMPRESSED_LANTERN;
    public static RegistryEntry<BlockDoubleCompressedLantern> DOUBLE_COMPRESSED_LANTERN;
    public static RegistryEntry<BlockTripleCompressedLantern> TRIPLE_COMPRESSED_LANTERN;

    private static final List<RegistryEntry<Item>> CREATIVE_ITEMS = new ArrayList<>();

    /**
     * Every registered block, in registration order. Kept separately from the fields
     * above so the client side render layer setup of each loader can iterate them
     * without knowing the individual names.
     */
    private static final List<RegistryEntry<? extends Block>> BLOCKS = new ArrayList<>();

    private ModBlocks() {
    }

    /**
     * Registers a block and remembers its handle for the render layer pass.
     */
    private static <T extends Block> RegistryEntry<T> registerBlock(IRegistrationHelper helper, String name, Supplier<T> supplier) {
        final RegistryEntry<T> entry = helper.registerBlock(name, supplier);
        BLOCKS.add(entry);
        return entry;
    }

    public static void register(IRegistrationHelper helper) {
        CREATIVE_ITEMS.clear();
        BLOCKS.clear();

        // ---- floor torches: original registry names ------------------------
        TORCHERINO = registerBlock(helper, "blocktorcherino",
                () -> new BlockTorcherino(torchProperties("blocktorcherino")));
        COMPRESSED_TORCHERINO = registerBlock(helper, "blockcompressedtorcherino",
                () -> new BlockCompressedTorcherino(torchProperties("blockcompressedtorcherino")));
        DOUBLE_COMPRESSED_TORCHERINO = registerBlock(helper, "blockdoublecompressedtorcherino",
                () -> new BlockDoubleCompressedTorcherino(torchProperties("blockdoublecompressedtorcherino")));
        TRIPLE_COMPRESSED_TORCHERINO = registerBlock(helper, "blocktriplecompressedtorcherino",
                () -> new BlockTripleCompressedTorcherino(torchProperties("blocktriplecompressedtorcherino")));

        // ---- wall torches: new names, no items -----------------------------
        WALL_TORCHERINO = registerBlock(helper, "wall_blocktorcherino",
                () -> new BlockWallTorcherino(torchProperties("wall_blocktorcherino")));
        WALL_COMPRESSED_TORCHERINO = registerBlock(helper, "wall_blockcompressedtorcherino",
                () -> new BlockWallCompressedTorcherino(torchProperties("wall_blockcompressedtorcherino")));
        WALL_DOUBLE_COMPRESSED_TORCHERINO = registerBlock(helper, "wall_blockdoublecompressedtorcherino",
                () -> new BlockWallDoubleCompressedTorcherino(torchProperties("wall_blockdoublecompressedtorcherino")));
        WALL_TRIPLE_COMPRESSED_TORCHERINO = registerBlock(helper, "wall_blocktriplecompressedtorcherino",
                () -> new BlockWallTripleCompressedTorcherino(torchProperties("wall_blocktriplecompressedtorcherino")));

        // ---- Lanterino: original registry names ----------------------------
        LANTERINO = registerBlock(helper, "blocklanterino",
                () -> new BlockLanterino(lanterinoProperties("blocklanterino")));
        COMPRESSED_LANTERINO = registerBlock(helper, "blockcompressedlanterino",
                () -> new BlockCompressedLanterino(lanterinoProperties("blockcompressedlanterino")));
        DOUBLE_COMPRESSED_LANTERINO = registerBlock(helper, "blockdoublecompressedlanterino",
                () -> new BlockDoubleCompressedLanterino(lanterinoProperties("blockdoublecompressedlanterino")));
        TRIPLE_COMPRESSED_LANTERINO = registerBlock(helper, "blocktriplecompressedlanterino",
                () -> new BlockTripleCompressedLanterino(lanterinoProperties("blocktriplecompressedlanterino")));

        // ---- Lantern: original registry names ------------------------------
        LANTERN = registerBlock(helper, "blocklantern",
                () -> new BlockLantern(lanternProperties("blocklantern")));
        COMPRESSED_LANTERN = registerBlock(helper, "blockcompressedlantern",
                () -> new BlockCompressedLantern(lanternProperties("blockcompressedlantern")));
        DOUBLE_COMPRESSED_LANTERN = registerBlock(helper, "blockdoublecompressedlantern",
                () -> new BlockDoubleCompressedLantern(lanternProperties("blockdoublecompressedlantern")));
        TRIPLE_COMPRESSED_LANTERN = registerBlock(helper, "blocktriplecompressedlantern",
                () -> new BlockTripleCompressedLantern(lanternProperties("blocktriplecompressedlantern")));

        // ---- items: one item per block --------------------------------------
        // Torches use StandingAndWallBlockItem so that placing against a wall produces
        // the wall variant, exactly like the vanilla torch item does. Both item classes
        // also print the recorded owner in the tooltip, see OwnerTooltip.
        CREATIVE_ITEMS.add(helper.registerItem("blocktorcherino", () -> new TorcherinoStandingAndWallBlockItem(
                TORCHERINO.get(), WALL_TORCHERINO.get(), Direction.DOWN, new Item.Properties().setId(itemKey("blocktorcherino")))));
        CREATIVE_ITEMS.add(helper.registerItem("blockcompressedtorcherino",
                () -> new TorcherinoStandingAndWallBlockItem(
                        COMPRESSED_TORCHERINO.get(), WALL_COMPRESSED_TORCHERINO.get(),
                        Direction.DOWN, new Item.Properties().setId(itemKey("blockcompressedtorcherino")))));
        CREATIVE_ITEMS.add(helper.registerItem("blockdoublecompressedtorcherino",
                () -> new TorcherinoStandingAndWallBlockItem(
                        DOUBLE_COMPRESSED_TORCHERINO.get(), WALL_DOUBLE_COMPRESSED_TORCHERINO.get(),
                        Direction.DOWN, new Item.Properties().setId(itemKey("blockdoublecompressedtorcherino")))));
        CREATIVE_ITEMS.add(helper.registerItem("blocktriplecompressedtorcherino",
                () -> new TorcherinoStandingAndWallBlockItem(
                        TRIPLE_COMPRESSED_TORCHERINO.get(), WALL_TRIPLE_COMPRESSED_TORCHERINO.get(),
                        Direction.DOWN, new Item.Properties().setId(itemKey("blocktriplecompressedtorcherino")))));

        CREATIVE_ITEMS.add(helper.registerItem("blocklanterino",
                () -> new TorcherinoBlockItem(LANTERINO.get(), new Item.Properties().setId(itemKey("blocklanterino")))));
        CREATIVE_ITEMS.add(helper.registerItem("blockcompressedlanterino",
                () -> new TorcherinoBlockItem(COMPRESSED_LANTERINO.get(), new Item.Properties().setId(itemKey("blockcompressedlanterino")))));
        CREATIVE_ITEMS.add(helper.registerItem("blockdoublecompressedlanterino",
                () -> new TorcherinoBlockItem(DOUBLE_COMPRESSED_LANTERINO.get(), new Item.Properties().setId(itemKey("blockdoublecompressedlanterino")))));
        CREATIVE_ITEMS.add(helper.registerItem("blocktriplecompressedlanterino",
                () -> new TorcherinoBlockItem(TRIPLE_COMPRESSED_LANTERINO.get(), new Item.Properties().setId(itemKey("blocktriplecompressedlanterino")))));

        CREATIVE_ITEMS.add(helper.registerItem("blocklantern",
                () -> new TorcherinoBlockItem(LANTERN.get(), new Item.Properties().setId(itemKey("blocklantern")))));
        CREATIVE_ITEMS.add(helper.registerItem("blockcompressedlantern",
                () -> new TorcherinoBlockItem(COMPRESSED_LANTERN.get(), new Item.Properties().setId(itemKey("blockcompressedlantern")))));
        CREATIVE_ITEMS.add(helper.registerItem("blockdoublecompressedlantern",
                () -> new TorcherinoBlockItem(DOUBLE_COMPRESSED_LANTERN.get(), new Item.Properties().setId(itemKey("blockdoublecompressedlantern")))));
        CREATIVE_ITEMS.add(helper.registerItem("blocktriplecompressedlantern",
                () -> new TorcherinoBlockItem(TRIPLE_COMPRESSED_LANTERN.get(), new Item.Properties().setId(itemKey("blocktriplecompressedlantern")))));
    }

    /**
     * Every item belonging to this mod, resolved on demand. Only valid once registration
     * has finished, which is when creative tabs are built.
     */
    public static List<Item> creativeItems() {
        final List<Item> resolved = new ArrayList<>(CREATIVE_ITEMS.size());
        for (RegistryEntry<Item> entry : CREATIVE_ITEMS) {
            final Item item = entry.get();
            if (item != null) {
                resolved.add(item);
            }
        }
        return Collections.unmodifiableList(resolved);
    }

    /**
     * Blocks of this mod, for the client render layer setup: without a cutout layer the transparent
     * torch pixels are painted black.
     */
    public static List<Block> blocksForRendering() {
        final List<Block> resolved = new ArrayList<>(BLOCKS.size());
        for (RegistryEntry<? extends Block> entry : BLOCKS) {
            final Block block = entry.get();
            if (block != null) {
                resolved.add(block);
            }
        }
        return Collections.unmodifiableList(resolved);
    }

    /**
     * Torch-like properties: light level 15, wood sound, zero hardness, no collision.
     */
    private static BlockBehaviour.Properties torchProperties(String name) {
        return BlockBehaviour.Properties.of()
                .noCollision()
                .instabreak()
                .lightLevel(state -> 15)
                .sound(BlockSoundSets.WOOD)
                .pushReaction(poppedByPiston())
                .setId(blockKey(name));
    }

    /**
     * Pumpkin-like properties: hardness 1.0, wood sound, light level 15 and the pumpkin
     * map colour.
     */
    private static BlockBehaviour.Properties lanterinoProperties(String name) {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_ORANGE)
                .strength(1.0F)
                .sound(BlockSoundSets.WOOD)
                .lightLevel(state -> 15)
                .pushReaction(poppedByPiston())
                .setId(blockKey(name));
    }

    /**
     * Lantern-like properties: the vanilla lantern values (hardness 3.5, lantern sound,
     * light level 15, no full occlusion) with the same zero-push behaviour as the other
     * Torcherino blocks.
     */
    private static BlockBehaviour.Properties lanternProperties(String name) {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(3.5F)
                .sound(BlockSoundSets.LANTERN)
                .lightLevel(state -> 15)
                .noOcclusion()
                .pushReaction(poppedByPiston())
                .setId(blockKey(name));
    }

    /** Registry key of one of our blocks; 26.x requires it on the properties before construction. */
    private static ResourceKey<Block> blockKey(String name) {
        return ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Constants.MOD_ID, name));
    }

    /** Registry key of one of our block items. */
    private static ResourceKey<Item> itemKey(String name) {
        return ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID, name));
    }

    /**
     * Torch like blocks are popped off by a piston. 26.3 renamed the constant to {@code POPPED}, so
     * it is looked up by name instead of being compiled in.
     */
    private static PushReaction poppedByPiston() {
        for (String name : new String[] {"POPPED", "DESTROY"}) {
            try {
                return PushReaction.valueOf(name);
            } catch (IllegalArgumentException ignored) {
                // Not this version; try the next name.
            }
        }
        return PushReaction.values()[0];
    }
}



