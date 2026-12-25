package com.chillpavz.touchups.tweak;

import com.chillpavz.touchups.config.Tweak;
import com.chillpavz.touchups.registry.TouchUpsItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Grindstone grinding for Craftable Gunpowder: one item in either input slot, the other slot
 * empty, gives its powder; taking the powder uses one input item. The grindstone has no recipe type,
 * so the table lives here.
 */
public final class Grinding {
    private Grinding() {
    }

    private static ItemStack output(ItemStack in) {
        if (in.isEmpty()) {
            return null;
        }
        Item item = in.getItem();
        if (item == Items.BONE) {
            return new ItemStack(TouchUpsItems.BONE_POWDER, 3);
        }
        if (item == Items.CHARCOAL) {
            return new ItemStack(TouchUpsItems.CHARCOAL_POWDER, 1);
        }
        if (item == Items.SULFUR) {
            return new ItemStack(TouchUpsItems.SULFUR_POWDER, 1);
        }
        if (item == Items.MAGMA_BLOCK) {
            return new ItemStack(TouchUpsItems.MAGMA_POWDER, 1);
        }
        return null;
    }

    public static boolean isGrindable(ItemStack stack) {
        return Tweak.CRAFTABLE_GUNPOWDER.on() && output(stack) != null;
    }

    /** null: not grinding, vanilla decides. */
    public static ItemStack result(ItemStack a, ItemStack b) {
        ItemStack fromA = output(a);
        ItemStack fromB = output(b);
        if (fromA == null && fromB == null) {
            return null;
        }
        if (!Tweak.CRAFTABLE_GUNPOWDER.on() || (!a.isEmpty() && !b.isEmpty())) {
            return ItemStack.EMPTY;
        }
        return fromA != null ? fromA : fromB;
    }

    /** The input slot being ground, or -1. */
    public static int grindingSlot(ItemStack a, ItemStack b) {
        if (!Tweak.CRAFTABLE_GUNPOWDER.on()) {
            return -1;
        }
        if (output(a) != null && b.isEmpty()) {
            return 0;
        }
        if (output(b) != null && a.isEmpty()) {
            return 1;
        }
        return -1;
    }
}
