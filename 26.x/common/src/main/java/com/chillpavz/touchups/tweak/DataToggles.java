package com.chillpavz.touchups.tweak;

import com.chillpavz.touchups.TouchUps;
import com.chillpavz.touchups.config.Tweak;
import net.minecraft.resources.Identifier;

import java.util.Set;

/**
 * Switches for the data tweaks. Every recipe this mod ships sits at touchups:TWEAK/..., and its
 * recipe-book advancement at touchups:recipes/TWEAK/...; a switched-off tweak's entries are
 * dropped when recipes and advancements are (re)built, so /reload applies a change.
 */
public final class DataToggles {
    private DataToggles() {
    }

    /**
     * Vanilla's own gear-to-nugget recipes, in the furnace and the blast furnace. While Blast
     * Recycling is on they are left out, so all recycling goes through its scaled recipes.
     */
    private static final Set<String> VANILLA_NUGGETS = Set.of(
            "iron_nugget_from_smelting", "iron_nugget_from_blasting", "gold_nugget_from_smelting",
            "gold_nugget_from_blasting", "copper_nugget_from_smelting", "copper_nugget_from_blasting");

    public static boolean recipeAllowed(Identifier id) {
        if ("minecraft".equals(id.getNamespace()) && VANILLA_NUGGETS.contains(id.getPath())) {
            return !Tweak.BLAST_RECYCLING.on();
        }
        return allowed(id, "");
    }

    public static boolean advancementAllowed(Identifier id) {
        if ("minecraft".equals(id.getNamespace()) && id.getPath().startsWith("recipes/")) {
            String name = id.getPath().substring(id.getPath().lastIndexOf('/') + 1);
            if (VANILLA_NUGGETS.contains(name)) {
                return !Tweak.BLAST_RECYCLING.on();
            }
        }
        return allowed(id, "recipes/");
    }

    private static boolean allowed(Identifier id, String prefix) {
        if (!TouchUps.MOD_ID.equals(id.getNamespace())) {
            return true;
        }
        String path = id.getPath();
        if (!path.startsWith(prefix)) {
            return true;
        }
        int slash = path.indexOf('/', prefix.length());
        Tweak tweak = slash < 0 ? null : Tweak.byKey(path.substring(prefix.length(), slash));
        return tweak == null || tweak.on();
    }
}
