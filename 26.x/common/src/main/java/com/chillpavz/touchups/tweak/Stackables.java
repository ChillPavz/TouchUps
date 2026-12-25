package com.chillpavz.touchups.tweak;

import com.chillpavz.touchups.config.StackGroup;
import com.chillpavz.touchups.config.TouchUpsConfig;
import com.chillpavz.touchups.config.Tweak;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MinecartItem;
import net.minecraft.world.level.block.BedBlock;

import java.util.function.ObjIntConsumer;

/**
 * Larger stacks for vanilla items, set as each item's default max_stack_size component at
 * startup, so a change needs a restart. Only the minecraft namespace is touched, and items are
 * matched by identity or id, never by component, because the event runs before components are final.
 */
public final class Stackables {
    private Stackables() {
    }

    /** Hands every changed item and its new size to the loader's component hook. */
    public static void forEach(ObjIntConsumer<Item> sink) {
        if (!Tweak.STACKABLES.on()) {
            return;
        }
        try {
            for (Item item : BuiltInRegistries.ITEM) {
                Identifier id = BuiltInRegistries.ITEM.getKey(item);
                if (!"minecraft".equals(id.getNamespace())) {
                    continue;
                }
                StackGroup group = group(item, id.getPath());
                if (group == null) {
                    continue;
                }
                int size = TouchUpsConfig.get().stackSize(group);
                if (size > group.vanilla) {
                    sink.accept(item, size);
                }
            }
        } catch (Throwable t) {
            Tweak.STACKABLES.fail(t);
        }
    }

    static StackGroup group(Item item, String path) {
        if (item == Items.POTION || item == Items.SPLASH_POTION || item == Items.LINGERING_POTION) {
            return StackGroup.POTIONS;
        }
        if (item == Items.MUSHROOM_STEW || item == Items.RABBIT_STEW || item == Items.BEETROOT_SOUP
                || item == Items.SUSPICIOUS_STEW) {
            return StackGroup.SOUPS;
        }
        if (item instanceof BoatItem || (item instanceof MinecartItem && item != Items.COMMAND_BLOCK_MINECART)) {
            return StackGroup.VEHICLES;
        }
        if (item == Items.SADDLE) {
            // A saddle with durability cannot stack, so it leaves the group while Saddle Durability is on.
            return SaddleDurability.active() ? null : StackGroup.SADDLES;
        }
        if (path.endsWith("_harness")) {
            return StackGroup.SADDLES;
        }
        if (item instanceof BlockItem block && block.getBlock() instanceof BedBlock) {
            return StackGroup.BEDS;
        }
        if (path.endsWith("_horse_armor") || path.endsWith("_nautilus_armor") || path.startsWith("music_disc_")
                || path.endsWith("_banner_pattern")) {
            return StackGroup.COLLECTIBLES;
        }
        if (item == Items.ENCHANTED_BOOK) {
            return StackGroup.ENCHANTED_BOOKS;
        }
        if (item == Items.SNOWBALL || item == Items.EGG || item == Items.BLUE_EGG || item == Items.BROWN_EGG) {
            return StackGroup.THROWABLES;
        }
        if (item == Items.CAKE) {
            return StackGroup.CAKE;
        }
        return null;
    }
}
