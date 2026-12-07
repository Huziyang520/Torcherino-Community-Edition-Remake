/*
 * Copyright (C) 2026 Huziyang520
 * SPDX-License-Identifier: MIT
 */

package com.sci.torcherino.platform.services;

import net.minecraft.resources.Identifier;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * Straightforward {@link RegistryEntry} backed by an id and a lazy supplier. Used on
 * Fabric, and as the building block for the Forge wrapper around {@code RegistryObject}.
 */
public final class SimpleRegistryEntry<T> implements RegistryEntry<T> {

    private final Identifier id;
    private final Supplier<T> supplier;

    public SimpleRegistryEntry(Identifier id, Supplier<T> supplier) {
        this.id = Objects.requireNonNull(id, "id");
        this.supplier = Objects.requireNonNull(supplier, "supplier");
    }

    @Override
    public Identifier getId() {
        return this.id;
    }

    @Override
    public T get() {
        return this.supplier.get();
    }

    @Override
    public String toString() {
        return "RegistryEntry[" + this.id + "]";
    }
}
