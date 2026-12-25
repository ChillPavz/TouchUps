package com.chillpavz.touchups.config;

import com.chillpavz.touchups.TouchUps;
import com.chillpavz.touchups.platform.Services;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * config/touchups.json. Plain JSON so the mod needs no config library; Cloth only draws a screen
 * over it when installed. Missing keys get their defaults and are written back, unknown keys are
 * dropped. A file that does not parse is left alone and the defaults are used, with one log line.
 */
public final class TouchUpsConfig {
    // Before instance: its initialiser reads these.
    public static final String[] HUD_ELEMENTS = {"clock", "compass", "other_dimension"};
    public static final String[] CORNERS = {"top_left", "top_right", "bottom_left", "bottom_right"};
    public static final int DEFAULT_MILK_BUCKETS = 1;
    public static final int MAX_MILK_BUCKETS = 8;
    public static final int DEFAULT_MILK_MINUTES = 5;
    public static final int MAX_MILK_MINUTES = 60;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static volatile TouchUpsConfig instance = new TouchUpsConfig().complete();

    public Map<String, Boolean> tweaks = new LinkedHashMap<>();
    public Map<String, Integer> stack_sizes = new LinkedHashMap<>();
    public boolean stronghold_frames_mineable = false;
    public double spawn_egg_chance_percent = 1.0;
    public double spawn_egg_looting_bonus_percent = 0.5;
    /** Milk an animal gives before its cooldown, in buckets; a bucket is always three bottles. */
    public int milk_buckets = DEFAULT_MILK_BUCKETS;
    public int milk_cooldown_minutes = DEFAULT_MILK_MINUTES;
    /** Corner of each Info HUD element: top_left, top_right, bottom_left or bottom_right. */
    public Map<String, String> hud_corners = new LinkedHashMap<>();


    public static TouchUpsConfig get() {
        return instance;
    }

    public boolean isOn(Tweak tweak) {
        return tweaks.getOrDefault(tweak.key, tweak.defaultOn);
    }

    public void set(Tweak tweak, boolean on) {
        tweaks.put(tweak.key, on);
    }

    public int stackSize(StackGroup group) {
        return Math.clamp(stack_sizes.getOrDefault(group.key, group.defaultSize), 1, 64);
    }

    public void setStackSize(StackGroup group, int size) {
        stack_sizes.put(group.key, Math.clamp(size, 1, 64));
    }

    public int milkBuckets() {
        return Math.clamp(milk_buckets, 1, MAX_MILK_BUCKETS);
    }

    public int milkCooldownMinutes() {
        return Math.clamp(milk_cooldown_minutes, 1, MAX_MILK_MINUTES);
    }

    public String hudCorner(String element) {
        return hud_corners.getOrDefault(element, "top_left");
    }

    private TouchUpsConfig complete() {
        Map<String, Boolean> t = new LinkedHashMap<>();
        for (Tweak tweak : Tweak.values()) {
            Boolean v = tweaks == null ? null : tweaks.get(tweak.key);
            t.put(tweak.key, v == null ? tweak.defaultOn : v);
        }
        tweaks = t;
        Map<String, Integer> s = new LinkedHashMap<>();
        for (StackGroup g : StackGroup.values()) {
            Integer v = stack_sizes == null ? null : stack_sizes.get(g.key);
            s.put(g.key, Math.clamp(v == null ? g.defaultSize : v, 1, 64));
        }
        stack_sizes = s;
        Map<String, String> c = new LinkedHashMap<>();
        for (String element : HUD_ELEMENTS) {
            String v = hud_corners == null ? null : hud_corners.get(element);
            c.put(element, v != null && java.util.Arrays.asList(CORNERS).contains(v) ? v : "top_left");
        }
        hud_corners = c;
        spawn_egg_chance_percent = clampPercent(spawn_egg_chance_percent);
        spawn_egg_looting_bonus_percent = clampPercent(spawn_egg_looting_bonus_percent);
        milk_buckets = milkBuckets();
        milk_cooldown_minutes = milkCooldownMinutes();
        return this;
    }

    private static double clampPercent(double v) {
        return Double.isFinite(v) ? Math.clamp(v, 0.0, 100.0) : 0.0;
    }

    private static Path file() {
        return Services.PLATFORM.configDir().resolve(TouchUps.MOD_ID + ".json");
    }

    public static void load() {
        Path path = file();
        TouchUpsConfig loaded = null;
        if (Files.exists(path)) {
            try (Reader r = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                loaded = GSON.fromJson(r, TouchUpsConfig.class);
            } catch (IOException | JsonParseException e) {
                TouchUps.LOG.warn("[{}] {} could not be read, so every tweak uses its default this session: {}",
                        TouchUps.MOD_NAME, path, e.getMessage());
                instance = new TouchUpsConfig().complete();
                return;
            }
        }
        instance = (loaded == null ? new TouchUpsConfig() : loaded).complete();
        save();
    }

    public static void save() {
        Path path = file();
        try {
            Files.createDirectories(path.getParent());
            try (Writer w = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                GSON.toJson(instance, w);
            }
        } catch (IOException e) {
            TouchUps.LOG.warn("[{}] could not write {}: {}", TouchUps.MOD_NAME, path, e.getMessage());
        }
    }
}
