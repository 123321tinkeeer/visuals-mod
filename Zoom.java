package com.example.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;

/** Smooth zoom: hold the zoom key to narrow the FOV, release to restore it. */
public final class Zoom {
    private static Integer savedFov = null;

    private Zoom() {}

    public static void tick(MinecraftClient client, boolean held) {
        SimpleOption<Integer> fov = client.options.getFov();

        if (client.player == null) {
            if (savedFov != null) {
                fov.setValue(savedFov);
                savedFov = null;
            }
            return;
        }

        int current = fov.getValue();
        if (held) {
            if (savedFov == null) savedFov = current;
            fov.setValue(Math.max(30, current - 12));
        } else if (savedFov != null) {
            int next = Math.min(savedFov, current + 12);
            fov.setValue(next);
            if (next >= savedFov) savedFov = null;
        }
    }
}
