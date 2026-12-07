/*
 * Copyright (C) 2026 Huziyang520
 * SPDX-License-Identifier: MIT
 */

package com.sci.torcherino.platform;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sci.torcherino.TorcherinoConfig;

import net.neoforged.neoforge.common.conditions.ICondition;

/**
 * Recipe condition backed by one boolean of the configuration, e.g.
 * {@code {"condition": "torcherino:config", "config": "overPoweredRecipe", "value": true}}.
 */
public record TorcherinoConfigCondition(String config, boolean expected) implements ICondition {

    public static final MapCodec<TorcherinoConfigCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.fieldOf("config").forGetter(TorcherinoConfigCondition::config),
            Codec.BOOL.fieldOf("value").forGetter(TorcherinoConfigCondition::expected)
    ).apply(instance, TorcherinoConfigCondition::new));

    @Override
    public boolean test(IContext context) {
        return TorcherinoConfig.flag(this.config) == this.expected;
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
