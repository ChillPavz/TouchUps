package com.chillpavz.touchups.config;

import com.chillpavz.touchups.TouchUps;

/**
 * One switch per tweak. The key is the config name, the lang suffix, and for data tweaks the
 * first folder of every recipe and advancement path the tweak ships, which is how the switch
 * reaches data without a loader condition.
 */
public enum Tweak {
    CRAFTABLE_GUNPOWDER("craftable_gunpowder", Category.RECIPES),
    END_PORTAL_FRAME_RECIPE("end_portal_frame_recipe", Category.RECIPES),
    END_PORTAL_FRAME_FACING("end_portal_frame_facing", Category.RECIPES),
    CAMPFIRE_LEATHER("campfire_leather", Category.RECIPES),
    CRAFTABLE_GLOW_INK("craftable_glow_ink", Category.RECIPES),
    MORE_BLASTING("more_blasting", Category.RECIPES),
    BLAST_RECYCLING("blast_recycling", Category.RECIPES),
    LEATHER_RECYCLING("leather_recycling", Category.RECIPES),
    STACKABLES("stackables", Category.ITEMS),
    SPLIT_OVERSIZED_STACKS("split_oversized_stacks", Category.ITEMS),
    SADDLE_DURABILITY("saddle_durability", Category.ITEMS),
    STACK_REFILL("stack_refill", Category.ITEMS),
    BOTTLED_AIR("bottled_air", Category.ITEMS),
    BOTTLED_MILK("bottled_milk", Category.ITEMS),
    MILK_COOLDOWN("milk_cooldown", Category.ITEMS),
    AQUATIC_TORCH("aquatic_torch", Category.ITEMS),
    INVENTORY_TOTEM("inventory_totem", Category.ITEMS),
    RAIN_FED_CROPS("rain_fed_crops", Category.FARMING),
    UNIVERSAL_BONE_MEAL("universal_bone_meal", Category.FARMING),
    BONE_MEAL_TO_FINISH("bone_meal_to_finish", Category.FARMING),
    BONE_MEAL_GRASS("bone_meal_grass", Category.FARMING),
    JUNGLE_SAPLINGS("jungle_saplings", Category.TREES),
    GLOWING_TORCHFLOWER("glowing_torchflower", Category.GLOW),
    DOUBLE_DOORS("double_doors", Category.WORLD),
    HEALING_CAMPFIRE("healing_campfire", Category.WORLD),
    CYCLE_PAINTINGS("cycle_paintings", Category.WORLD),
    XP_ORB_MERGING("xp_orb_merging", Category.WORLD),
    SILK_TOUCH_BUDDING_AMETHYST("silk_touch_budding_amethyst", Category.SILK_TOUCH),
    SILK_TOUCH_SPAWNER("silk_touch_spawner", Category.SILK_TOUCH),
    SILK_TOUCH_TRIAL_SPAWNER("silk_touch_trial_spawner", Category.SILK_TOUCH),
    SILK_TOUCH_END_PORTAL_FRAME("silk_touch_end_portal_frame", Category.SILK_TOUCH),
    SPAWN_EGG_DROPS("spawn_egg_drops", Category.MOBS),
    DISMOUNT_MOBS("dismount_mobs", Category.MOBS),
    INFO_HUD_CLOCK("info_hud_clock", Category.INFO),
    INFO_HUD_COMPASS("info_hud_compass", Category.INFO),
    INFO_HUD_OTHER_DIMENSION("info_hud_other_dimension", Category.INFO, false),
    PORTAL_COORDS_COMMAND("portal_coords_command", Category.INFO),
    TRIAL_SPAWNER_TIMER("trial_spawner_timer", Category.INFO),
    WORLD_PLAY_TIME("world_play_time", Category.INFO),
    DEEP_DARK_SUBTITLES("deep_dark_subtitles", Category.INFO);

    public enum Category { RECIPES, ITEMS, FARMING, TREES, GLOW, WORLD, SILK_TOUCH, MOBS, INFO }

    public final String key;
    public final Category category;
    public final boolean defaultOn;
    private volatile boolean failed;

    Tweak(String key, Category category) {
        this(key, category, true);
    }

    Tweak(String key, Category category, boolean defaultOn) {
        this.key = key;
        this.category = category;
        this.defaultOn = defaultOn;
    }

    /** On in the config and not switched off by a failure this session. */
    public boolean on() {
        return !failed && TouchUpsConfig.get().isOn(this);
    }

    /** A failing tweak switches itself off until restart and says so once; the game carries on. */
    public void fail(Throwable t) {
        if (!failed) {
            failed = true;
            TouchUps.LOG.error("[{}] '{}' failed and is switched off until the game restarts", TouchUps.MOD_NAME, key, t);
        }
    }

    public static Tweak byKey(String key) {
        for (Tweak t : values()) {
            if (t.key.equals(key)) {
                return t;
            }
        }
        return null;
    }
}
