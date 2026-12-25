package com.chillpavz.touchups.client;

import net.minecraft.client.Minecraft;

/** Client entry points both loaders call. */
public final class TouchUpsClient {
    private TouchUpsClient() {
    }

    /** End of every client tick (inside vanilla's gizmo collector). */
    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        TrialTimerClient.tick(mc);
        DeepDarkSubtitles.tick(mc);
        if (mc.level != null) {
            WorldPlayTime.forget(); // a world being played: its time is re-read on the next visit to the list
        }
    }
}
