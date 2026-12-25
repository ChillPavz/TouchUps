package com.chillpavz.touchups.client;

import com.chillpavz.touchups.TouchUps;
import com.chillpavz.touchups.config.Tweak;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.LevelSummary;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Time played in each world, drawn at the top right of its world list entry. Read from the
 * world's own statistics file for the local player, without loading the world. The clock is a
 * sprite and never an item: item components are not bound until a world has been loaded.
 */
public final class WorldPlayTime {
    /** Seven pixels square, in the same grey as the text. */
    private static final Identifier ICON = TouchUps.id("world_play_time_clock");
    private static final int ICON_SIZE = 7;
    private static final int ICON_GAP = 2;
    private static final Map<String, Long> CACHE = new ConcurrentHashMap<>();

    private WorldPlayTime() {
    }

    public static void draw(GuiGraphicsExtractor g, LevelSummary summary, int right, int top) {
        if (!Tweak.WORLD_PLAY_TIME.on()) {
            return;
        }
        try {
            Minecraft mc = Minecraft.getInstance();
            long ticks = ticks(mc, summary);
            if (ticks <= 0) {
                return;
            }
            String text = format(ticks);
            int width = mc.font.width(text);
            g.text(mc.font, text, right - width, top + 1, 0xFF808080, false);
            g.blitSprite(GuiPipeline.TEXTURED, ICON, right - width - ICON_GAP - ICON_SIZE, top + 1, ICON_SIZE, ICON_SIZE);
        } catch (Throwable t) {
            Tweak.WORLD_PLAY_TIME.fail(t);
        }
    }

    /** Drop cached values, so a world just played shows its new time. */
    public static void forget() {
        CACHE.clear();
    }

    private static long ticks(Minecraft mc, LevelSummary summary) {
        return CACHE.computeIfAbsent(summary.getLevelId(), id -> {
            Path world = mc.getLevelSource().getLevelPath(id);
            String file = mc.getUser().getProfileId() + ".json";
            for (Path p : new Path[]{world.resolve("players").resolve("stats").resolve(file), world.resolve("stats").resolve(file)}) {
                if (Files.isRegularFile(p)) {
                    try (Reader r = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
                        JsonObject custom = JsonParser.parseReader(r).getAsJsonObject()
                                .getAsJsonObject("stats").getAsJsonObject("minecraft:custom");
                        return custom != null && custom.has("minecraft:play_time") ? custom.get("minecraft:play_time").getAsLong() : 0L;
                    } catch (Exception e) {
                        return 0L;
                    }
                }
            }
            return 0L;
        });
    }

    static String format(long ticks) {
        long minutes = ticks / 1200L;
        long hours = minutes / 60L;
        return hours > 0
                ? Component.translatable("touchups.world_play_time.hours", hours, minutes % 60).getString()
                : Component.translatable("touchups.world_play_time.minutes", minutes).getString();
    }
}
