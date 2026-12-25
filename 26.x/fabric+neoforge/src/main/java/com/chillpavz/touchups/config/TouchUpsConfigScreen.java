package com.chillpavz.touchups.config;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;

/**
 * The optional settings screen, drawn by Cloth Config over config/touchups.json. Loaded only
 * when Cloth is installed; identical on both loaders, so it lives in fabric+neoforge.
 */
public final class TouchUpsConfigScreen {
    private TouchUpsConfigScreen() {
    }

    public static Screen create(Screen parent) {
        TouchUpsConfig cfg = TouchUpsConfig.get();
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.translatable("touchups.config.title"))
                .setSavingRunnable(TouchUpsConfig::save);
        ConfigEntryBuilder entries = builder.entryBuilder();

        for (Tweak.Category category : Tweak.Category.values()) {
            ConfigCategory screen = builder.getOrCreateCategory(
                    Component.translatable("touchups.config.category." + category.name().toLowerCase(Locale.ROOT)));
            for (Tweak tweak : Tweak.values()) {
                if (tweak.category != category) {
                    continue;
                }
                screen.addEntry(entries.startBooleanToggle(Component.translatable("touchups.config." + tweak.key), cfg.isOn(tweak))
                        .setDefaultValue(tweak.defaultOn)
                        .setTooltip(Component.translatable("touchups.config." + tweak.key + ".tooltip"))
                        .setSaveConsumer(on -> cfg.set(tweak, on))
                        .build());
                if (tweak.key.startsWith("info_hud_")) {
                    String element = tweak.key.substring("info_hud_".length());
                    screen.addEntry(entries.startSelector(Component.translatable("touchups.config.hud_corner"),
                                    TouchUpsConfig.CORNERS, cfg.hudCorner(element))
                            .setDefaultValue("top_left")
                            .setNameProvider(c -> Component.translatable("touchups.config.corner." + c))
                            .setSaveConsumer(c -> cfg.hud_corners.put(element, c))
                            .build());
                } else if (tweak == Tweak.STACKABLES) {
                    for (StackGroup group : StackGroup.values()) {
                        screen.addEntry(entries.startIntSlider(Component.translatable("touchups.config.stack." + group.key),
                                        cfg.stackSize(group), 1, 64)
                                .setDefaultValue(group.defaultSize)
                                .setTooltip(Component.translatable("touchups.config.stack.tooltip", group.vanilla))
                                .setSaveConsumer(size -> cfg.setStackSize(group, size))
                                .build());
                    }
                } else if (tweak == Tweak.MILK_COOLDOWN) {
                    screen.addEntry(entries.startIntSlider(Component.translatable("touchups.config.milk_buckets"),
                                    cfg.milkBuckets(), 1, TouchUpsConfig.MAX_MILK_BUCKETS)
                            .setDefaultValue(TouchUpsConfig.DEFAULT_MILK_BUCKETS)
                            .setTextGetter(n -> Component.translatable("touchups.config.milk_buckets.value", n, n * 3))
                            .setTooltip(Component.translatable("touchups.config.milk_buckets.tooltip"))
                            .setSaveConsumer(n -> cfg.milk_buckets = n)
                            .build());
                    screen.addEntry(entries.startIntSlider(Component.translatable("touchups.config.milk_cooldown_minutes"),
                                    cfg.milkCooldownMinutes(), 1, TouchUpsConfig.MAX_MILK_MINUTES)
                            .setDefaultValue(TouchUpsConfig.DEFAULT_MILK_MINUTES)
                            .setTooltip(Component.translatable("touchups.config.milk_cooldown_minutes.tooltip"))
                            .setSaveConsumer(n -> cfg.milk_cooldown_minutes = n)
                            .build());
                } else if (tweak == Tweak.SILK_TOUCH_END_PORTAL_FRAME) {
                    screen.addEntry(entries.startBooleanToggle(Component.translatable("touchups.config.stronghold_frames_mineable"),
                                    cfg.stronghold_frames_mineable)
                            .setDefaultValue(false)
                            .setTooltip(Component.translatable("touchups.config.stronghold_frames_mineable.tooltip"))
                            .setSaveConsumer(on -> cfg.stronghold_frames_mineable = on)
                            .build());
                } else if (tweak == Tweak.SPAWN_EGG_DROPS) {
                    screen.addEntry(entries.startDoubleField(Component.translatable("touchups.config.spawn_egg_chance_percent"),
                                    cfg.spawn_egg_chance_percent)
                            .setDefaultValue(1.0).setMin(0.0).setMax(100.0)
                            .setTooltip(Component.translatable("touchups.config.spawn_egg_chance_percent.tooltip"))
                            .setSaveConsumer(v -> cfg.spawn_egg_chance_percent = v)
                            .build());
                    screen.addEntry(entries.startDoubleField(Component.translatable("touchups.config.spawn_egg_looting_bonus_percent"),
                                    cfg.spawn_egg_looting_bonus_percent)
                            .setDefaultValue(0.5).setMin(0.0).setMax(100.0)
                            .setTooltip(Component.translatable("touchups.config.spawn_egg_looting_bonus_percent.tooltip"))
                            .setSaveConsumer(v -> cfg.spawn_egg_looting_bonus_percent = v)
                            .build());
                }
            }
        }
        return builder.build();
    }
}
