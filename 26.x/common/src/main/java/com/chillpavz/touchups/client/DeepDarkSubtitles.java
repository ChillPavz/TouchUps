package com.chillpavz.touchups.client;

import com.chillpavz.touchups.config.Tweak;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Util;
import net.minecraft.world.level.biome.Biomes;

/**
 * Subtitles switch on when the player enters the Deep Dark and back off when they leave, but only
 * if this switched them on: a player who already had subtitles on keeps them, and one who turns
 * them off while inside is not overruled. On leaving the biome no new subtitle is added, and the
 * option goes off once the ones on screen have faded out. Leaving the world switches it off at once.
 */
public final class DeepDarkSubtitles {
    /** How long vanilla shows a subtitle, before the notification display time setting. */
    private static final double SUBTITLE_MILLIS = 3000.0;
    private static boolean turnedOn;
    /** When the fade must be over at the latest, or 0 while not fading. */
    private static long fadeEnd;

    private DeepDarkSubtitles() {
    }

    public static void tick(Minecraft mc) {
        try {
            var subtitles = mc.options.showSubtitles();
            boolean inWorld = mc.player != null && mc.level != null;
            boolean inside = inWorld && Tweak.DEEP_DARK_SUBTITLES.on()
                    && mc.level.getBiome(mc.player.blockPosition()).is(Biomes.DEEP_DARK);
            if (turnedOn && !subtitles.get()) {
                // The player switched them off: their choice stands until they leave.
                fadeEnd = 0;
                if (!inside) {
                    turnedOn = false;
                }
            } else if (inside) {
                fadeEnd = 0;
                if (!turnedOn && !subtitles.get()) {
                    subtitles.set(true);
                    turnedOn = true;
                }
            } else if (turnedOn) {
                long now = Util.getMillis();
                if (inWorld && fadeEnd == 0) {
                    fadeEnd = now + (long) (SUBTITLE_MILLIS * mc.options.notificationDisplayTime().get());
                } else if (!inWorld || now >= fadeEnd) {
                    subtitles.set(false);
                    turnedOn = false;
                    fadeEnd = 0;
                }
            }
        } catch (Throwable t) {
            fadeEnd = 0;
            Tweak.DEEP_DARK_SUBTITLES.fail(t);
        }
    }

    /** True while the last subtitles fade out after leaving: no sound may add or renew one. */
    public static boolean fading() {
        return fadeEnd != 0;
    }
}
