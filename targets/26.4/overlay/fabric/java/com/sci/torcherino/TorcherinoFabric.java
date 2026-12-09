/*
 * Copyright (C) 2026 Huziyang520
 * SPDX-License-Identifier: MIT
 */

package com.sci.torcherino;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sci.torcherino.blocks.ModBlockEntities;
import com.sci.torcherino.blocks.ModBlocks;
import com.sci.torcherino.network.TorcherinoFabricNetworking;
import com.sci.torcherino.platform.Services;

import fuzs.forgeconfigapiport.fabric.api.v6.ConfigRegistry;
import fuzs.forgeconfigapiport.fabric.api.v6.ModConfigEvents;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.minecraft.resources.Identifier;
import net.minecraft.core.HolderGetter;
import fuzs.forgeconfigapiport.fabric.fml.config.ModConfig;

/**
 * Fabric entry point. Registration happens first so that every {@code ModBlocks} field
 * is populated before {@link Torcherino#init()} reads the blacklist.
 */
public class TorcherinoFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        registerConfig();
        ModBlocks.register(Services.REGISTRATION);
        ModBlockEntities.register(Services.REGISTRATION);
        registerRecipeConditions();
        TorcherinoFabricNetworking.registerServerReceivers();
        TorcherinoFabricEvents.register();
        Torcherino.init();
    }

    /**
     * Hands both files to Forge Config API Port, the config system this loader runs on, and
     * mirrors every loaded or edited file into {@link TorcherinoConfig}.
     */
    private static void registerConfig() {
        ConfigRegistry.INSTANCE.register(Constants.MOD_ID, ModConfig.Type.CLIENT,
                TorcherinoConfigSpec.Client.SPEC, TorcherinoConfig.CLIENT_FILE_NAME);
        ConfigRegistry.INSTANCE.register(Constants.MOD_ID, ModConfig.Type.valueOf(TorcherinoConfigSpec.serverTypeName()),
                TorcherinoConfigSpec.Server.SPEC, TorcherinoConfig.SERVER_FILE_NAME);
        ModConfigEvents.loading(Constants.MOD_ID).register(TorcherinoConfigSpec::apply);
        ModConfigEvents.reloading(Constants.MOD_ID).register(TorcherinoConfigSpec::apply);
    }

    /**
     * Recipe condition for {@code fabric:load_conditions}. An unregistered id makes Fabric skip the
     * recipe, so the id has to be registered here.
     */
    private static void registerRecipeConditions() {
        ResourceConditions.register(ConfigCondition.TYPE);
    }

    /** {@code torcherino:config} condition, backed by one boolean of the configuration. */
    public record ConfigCondition(String config, boolean value) implements ResourceCondition {

        public static final MapCodec<ConfigCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.STRING.fieldOf("config").forGetter(ConfigCondition::config),
                Codec.BOOL.fieldOf("value").forGetter(ConfigCondition::value)
        ).apply(instance, ConfigCondition::new));

        public static final ResourceConditionType<ConfigCondition> TYPE = ResourceConditionType.create(
                Identifier.fromNamespaceAndPath(Constants.MOD_ID, "config"), CODEC);

        @Override
        public ResourceConditionType<?> getType() {
            return TYPE;
        }

        @Override
        public boolean test(HolderGetter.Provider lookup) {
            return TorcherinoConfig.flag(this.config) == this.value;
        }
    }
}


