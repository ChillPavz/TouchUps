package com.chillpavz.touchups.tweak;

import com.chillpavz.touchups.config.Tweak;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.function.Predicate;

/**
 * When the last item in a hand is used up (placed, eaten, drunk, thrown), the same item with the
 * same components moves into that hand from the inventory. A leftover that eating or drinking put
 * in the hand (a bottle, a bowl) moves to the inventory first; a bucket emptied by pouring stays. A tool that breaks is replaced by another of
 * the same item. Survival and adventure only.
 */
public final class StackRefill {
    private StackRefill() {
    }

    /** After a use: before is a copy of what the hand held when the use began. */
    public static void afterUse(ServerPlayer player, InteractionHand hand, ItemStack before) {
        if (before.isEmpty() || before.getCount() != 1 || !Tweak.STACK_REFILL.on() || player.hasInfiniteMaterials()) {
            return;
        }
        try {
            ItemStack now = player.getItemInHand(hand);
            if (!now.isEmpty() && (now.is(before.getItem()) || !before.has(DataComponents.CONSUMABLE))) {
                // Still holding it, or it turned into something else that is not a leftover of
                // eating or drinking (a water bucket poured out stays an empty bucket in hand).
                return;
            }
            refill(player, hand, s -> ItemStack.isSameItemSameComponents(s, before));
        } catch (Throwable t) {
            Tweak.STACK_REFILL.fail(t);
        }
    }

    /** After a held tool broke. */
    public static void afterBreak(ServerPlayer player, InteractionHand hand, Item item) {
        if (!Tweak.STACK_REFILL.on() || player.hasInfiniteMaterials() || !player.getItemInHand(hand).isEmpty()) {
            return;
        }
        try {
            refill(player, hand, s -> s.is(item));
        } catch (Throwable t) {
            Tweak.STACK_REFILL.fail(t);
        }
    }

    private static void refill(ServerPlayer player, InteractionHand hand, Predicate<ItemStack> wanted) {
        Inventory inv = player.getInventory();
        int skip = hand == InteractionHand.MAIN_HAND ? inv.getSelectedSlot() : -1;
        var items = inv.getNonEquipmentItems();
        for (int i = 0; i < items.size(); i++) {
            ItemStack s = items.get(i);
            if (i == skip || s.isEmpty() || !wanted.test(s)) {
                continue;
            }
            ItemStack leftover = player.getItemInHand(hand);
            items.set(i, ItemStack.EMPTY);
            player.setItemInHand(hand, s);
            if (!leftover.isEmpty() && !inv.add(leftover)) {
                player.drop(leftover, false, Prediction.SERVER_ONLY);
            }
            inv.setChanged();
            return;
        }
    }
}
