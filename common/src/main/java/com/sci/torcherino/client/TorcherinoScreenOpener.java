/*
 * Copyright (C) 2026 Huziyang520
 * SPDX-License-Identifier: MIT
 */

package com.sci.torcherino.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;

import java.lang.reflect.Method;

/**
 * Opens a screen on the next game thread task: a screen switched mid tick is composited differently
 * for one frame.
 */
public final class TorcherinoScreenOpener {

    /** {@code Gui#setScreen} (26.2+) or {@code Minecraft#setScreen} (26.1.2). */
    private static Method setScreen;
    private static boolean resolved;

    private TorcherinoScreenOpener() {
    }

    public static void open(Screen screen) {
        final Minecraft minecraft = Minecraft.getInstance();
        minecraft.execute(() -> show(minecraft, screen));
    }

    private static void show(Minecraft minecraft, Screen screen) {
        final Method method = resolve();
        if (method != null) {
            try {
                final Object target = method.getDeclaringClass() == Gui.class ? minecraft.gui : minecraft;
                method.invoke(target, screen);
                return;
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // Fall through: the forced frame below still shows the screen.
            }
        }
        minecraft.setScreenAndShow(screen);
    }

    private static Method resolve() {
        if (resolved) {
            return setScreen;
        }
        resolved = true;
        setScreen = find(Gui.class, "setScreen");
        if (setScreen == null) {
            setScreen = find(Minecraft.class, "setScreen");
        }
        return setScreen;
    }

    private static Method find(Class<?> owner, String name) {
        try {
            return owner.getMethod(name, Screen.class);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }
}
