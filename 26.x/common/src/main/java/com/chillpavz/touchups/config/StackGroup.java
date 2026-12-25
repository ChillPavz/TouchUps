package com.chillpavz.touchups.config;

/** The Stackables groups. vanilla is the group's vanilla stack size; a setting at or below it changes nothing. */
public enum StackGroup {
    POTIONS("potions", 16, 1),
    SOUPS("soups", 16, 1),
    VEHICLES("vehicles", 16, 1),
    SADDLES("saddles", 16, 1),
    BEDS("beds", 16, 1),
    COLLECTIBLES("collectibles", 16, 1),
    ENCHANTED_BOOKS("enchanted_books", 16, 1),
    THROWABLES("throwables", 64, 16),
    CAKE("cake", 16, 1);

    public final String key;
    public final int defaultSize;
    public final int vanilla;

    StackGroup(String key, int defaultSize, int vanilla) {
        this.key = key;
        this.defaultSize = defaultSize;
        this.vanilla = vanilla;
    }
}
